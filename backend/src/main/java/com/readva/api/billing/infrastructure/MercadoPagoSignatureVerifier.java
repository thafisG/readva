package com.readva.api.billing.infrastructure;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Valida o header x-signature ("ts=...,v1=...") do Mercado Pago.
 * Manifest: "id:[data.id];request-id:[x-request-id];ts:[ts];" assinado com HMAC-SHA256.
 */
public final class MercadoPagoSignatureVerifier {
    private final byte[] secret;

    public MercadoPagoSignatureVerifier(String secret) {
        this.secret = secret == null ? new byte[0] : secret.getBytes(StandardCharsets.UTF_8);
    }

    public boolean isValid(String signatureHeader, String requestId, String dataId) {
        if (secret.length == 0 || signatureHeader == null || requestId == null || dataId == null) {
            return false;
        }
        String ts = null;
        String v1 = null;
        for (String part : signatureHeader.split(",")) {
            String[] keyValue = part.trim().split("=", 2);
            if (keyValue.length == 2) {
                if ("ts".equals(keyValue[0])) {
                    ts = keyValue[1];
                } else if ("v1".equals(keyValue[0])) {
                    v1 = keyValue[1];
                }
            }
        }
        if (ts == null || v1 == null) {
            return false;
        }
        String id = dataId.matches("[A-Za-z0-9]+") ? dataId.toLowerCase(Locale.ROOT) : dataId;
        String manifest = "id:" + id + ";request-id:" + requestId + ";ts:" + ts + ";";
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            String expected = HexFormat.of().formatHex(mac.doFinal(manifest.getBytes(StandardCharsets.UTF_8)));
            return MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    v1.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException | InvalidKeyException exception) {
            return false;
        }
    }
}
