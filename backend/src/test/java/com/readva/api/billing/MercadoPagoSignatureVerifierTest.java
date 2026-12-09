package com.readva.api.billing;

import static org.assertj.core.api.Assertions.assertThat;

import com.readva.api.billing.infrastructure.MercadoPagoSignatureVerifier;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;

class MercadoPagoSignatureVerifierTest {
    private static final String SECRET = "segredo-de-teste";

    private static String sign(String dataId, String requestId, String ts) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        String manifest = "id:" + dataId + ";request-id:" + requestId + ";ts:" + ts + ";";
        return HexFormat.of().formatHex(mac.doFinal(manifest.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void acceptsValidSignature() throws Exception {
        String header = "ts=1700000000,v1=" + sign("abc123", "req-1", "1700000000");
        assertThat(new MercadoPagoSignatureVerifier(SECRET).isValid(header, "req-1", "abc123")).isTrue();
    }

    @Test
    void lowercasesAlphanumericDataId() throws Exception {
        String header = "ts=1700000000,v1=" + sign("abc123", "req-1", "1700000000");
        assertThat(new MercadoPagoSignatureVerifier(SECRET).isValid(header, "req-1", "ABC123")).isTrue();
    }

    @Test
    void rejectsTamperedDataId() throws Exception {
        String header = "ts=1700000000,v1=" + sign("abc123", "req-1", "1700000000");
        assertThat(new MercadoPagoSignatureVerifier(SECRET).isValid(header, "req-1", "outro")).isFalse();
    }

    @Test
    void rejectsWrongSecretMissingHeaderAndEmptySecret() throws Exception {
        String header = "ts=1700000000,v1=" + sign("abc123", "req-1", "1700000000");
        assertThat(new MercadoPagoSignatureVerifier("errado").isValid(header, "req-1", "abc123")).isFalse();
        assertThat(new MercadoPagoSignatureVerifier(SECRET).isValid(null, "req-1", "abc123")).isFalse();
        assertThat(new MercadoPagoSignatureVerifier("").isValid(header, "req-1", "abc123")).isFalse();
    }
}
