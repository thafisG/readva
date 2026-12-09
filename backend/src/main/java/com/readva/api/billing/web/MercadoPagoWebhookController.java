package com.readva.api.billing.web;

import com.readva.api.billing.application.PaymentWebhookService;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks/mercadopago")
@ConditionalOnProperty(prefix = "readva.billing", name = "enabled", havingValue = "true")
public class MercadoPagoWebhookController {
    private final PaymentWebhookService webhookService;

    public MercadoPagoWebhookController(PaymentWebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @PostMapping
    public ResponseEntity<Void> receive(
            @RequestParam(name = "data.id", required = false) String dataId,
            @RequestParam(name = "type", required = false) String queryType,
            @RequestHeader(name = "x-signature", required = false) String signature,
            @RequestHeader(name = "x-request-id", required = false) String requestId,
            @RequestBody(required = false) Map<String, Object> body) {
        String topic = queryType != null ? queryType : stringOf(body, "type");
        webhookService.handle(new PaymentWebhookService.Notification(
                topic, stringOf(body, "id"), dataId, requestId, signature));
        return ResponseEntity.ok().build();
    }

    private static String stringOf(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        return value == null ? null : value.toString();
    }
}
