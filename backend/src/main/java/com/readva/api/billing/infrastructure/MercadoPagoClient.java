package com.readva.api.billing.infrastructure;

import com.readva.api.billing.application.SubscriptionPaymentProvider;
import com.readva.api.billing.domain.BillingCycle;
import com.readva.api.billing.domain.ProviderSubscriptionState;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
@ConditionalOnProperty(prefix = "readva.billing", name = "enabled", havingValue = "true")
public class MercadoPagoClient implements SubscriptionPaymentProvider {
    private static final Logger log = LoggerFactory.getLogger(MercadoPagoClient.class);
    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
            new ParameterizedTypeReference<>() {};

    private final BillingProperties.MercadoPago config;
    private final RestClient http;
    private final MercadoPagoSignatureVerifier verifier;

    public MercadoPagoClient(BillingProperties properties) {
        this.config = properties.mercadoPago();
        requireConfigured();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.http = RestClient.builder()
                .baseUrl(config.apiBaseUrl())
                .requestFactory(factory)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + config.accessToken())
                .build();
        this.verifier = new MercadoPagoSignatureVerifier(config.webhookSecret());
    }

    private void requireConfigured() {
        if (isBlank(config.accessToken()) || isBlank(config.webhookSecret())
                || isBlank(config.backUrl()) || isBlank(config.webhookUrl())
                || config.amount() == null || config.amount().signum() <= 0) {
            throw new IllegalStateException(
                    "readva.billing.enabled=true exige MP_ACCESS_TOKEN, MP_WEBHOOK_SECRET, "
                            + "BILLING_BACK_URL, BILLING_WEBHOOK_URL e BILLING_PLUS_AMOUNT > 0.");
        }
    }

    @Override
    public String name() {
        return "MERCADO_PAGO";
    }

    @Override
    public CheckoutSession createCheckout(UUID readerId, String payerEmail, BillingCycle billingCycle) {
        Map<String, Object> autoRecurring = new LinkedHashMap<>();
        autoRecurring.put("frequency", billingCycle.months());
        autoRecurring.put("frequency_type", "months");
        autoRecurring.put("transaction_amount", billingCycle.amountFor(config.amount()));
        autoRecurring.put("currency_id", config.currency());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("reason", config.reason() + " · " + billingCycle.label());
        body.put("external_reference", readerId.toString());
        body.put("payer_email", payerEmail);
        body.put("back_url", config.backUrl());
        body.put("notification_url", config.webhookUrl());
        body.put("status", "pending");
        body.put("auto_recurring", autoRecurring);

        try {
            Map<String, Object> response = http.post()
                    .uri("/preapproval")
                    .header("X-Idempotency-Key", UUID.randomUUID().toString())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(MAP_TYPE);
            String id = text(response, "id");
            String url = text(response, "init_point");
            if (id == null || url == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Resposta inesperada do provedor.");
            }
            return new CheckoutSession(id, url);
        } catch (RestClientException exception) {
            log.warn("Falha ao criar assinatura no Mercado Pago: {}", exception.getClass().getSimpleName());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Não foi possível iniciar o checkout.");
        }
    }

    @Override
    public Optional<ProviderSubscriptionState> fetchSubscription(String providerSubscriptionId) {
        try {
            Map<String, Object> response = http.get()
                    .uri("/preapproval/{id}", providerSubscriptionId)
                    .retrieve()
                    .body(MAP_TYPE);
            if (response == null) {
                return Optional.empty();
            }
            return Optional.of(new ProviderSubscriptionState(
                    text(response, "id"),
                    text(response, "external_reference"),
                    ProviderSubscriptionState.Status.fromProvider(text(response, "status")),
                    parseInstant(text(response, "next_payment_date"))));
        } catch (HttpClientErrorException.NotFound notFound) {
            return Optional.empty();
        }
        // Demais erros sobem: o webhook responde 5xx e o Mercado Pago reenvia.
    }

    @Override
    public Optional<AuthorizedPayment> fetchAuthorizedPayment(String authorizedPaymentId) {
        try {
            Map<String, Object> response = http.get()
                    .uri("/authorized_payments/{id}", authorizedPaymentId)
                    .retrieve()
                    .body(MAP_TYPE);
            if (response == null) {
                return Optional.empty();
            }
            Object paymentValue = response.get("payment");
            String paymentStatus = null;
            if (paymentValue instanceof Map<?, ?> payment) {
                Object status = payment.get("status");
                paymentStatus = status == null ? null : status.toString();
            }
            return Optional.of(new AuthorizedPayment(
                    text(response, "preapproval_id"),
                    text(response, "external_reference"),
                    paymentStatus));
        } catch (HttpClientErrorException.NotFound notFound) {
            return Optional.empty();
        }
    }

    @Override
    public boolean isValidWebhookSignature(String signatureHeader, String requestId, String dataId) {
        return verifier.isValid(signatureHeader, requestId, dataId);
    }

    private static String text(Map<String, Object> map, String key) {
        Object value = map == null ? null : map.get(key);
        return value == null ? null : value.toString();
    }

    private static Instant parseInstant(String raw) {
        if (raw == null) {
            return null;
        }
        try {
            return OffsetDateTime.parse(raw).toInstant();
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
