package com.readva.api.billing.infrastructure;

import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "readva.billing")
public record BillingProperties(boolean enabled, @DefaultValue MercadoPago mercadoPago) {

    public record MercadoPago(
            @DefaultValue("https://api.mercadopago.com") String apiBaseUrl,
            String accessToken,
            String webhookSecret,
            @DefaultValue("0") BigDecimal amount,
            @DefaultValue("BRL") String currency,
            @DefaultValue("Readva Plus") String reason,
            String backUrl,
            String webhookUrl) {}
}
