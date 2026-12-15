package luvan.podat.integration.security;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AesGcmSecretCipherTest {
    private final String base64Key = Base64.getEncoder().encodeToString(new byte[32]);

    @Test
    void encryptsAndDecryptsPayloadWithRandomNonce() {
        AesGcmSecretCipher cipher = new AesGcmSecretCipher(base64Key);

        String first = cipher.encrypt("{\"password\":\"secret\"}");
        String second = cipher.encrypt("{\"password\":\"secret\"}");

        assertNotEquals(first, second);
        assertEquals("{\"password\":\"secret\"}", cipher.decrypt(first));
    }

    @Test
    void rejectsTamperedPayload() {
        AesGcmSecretCipher cipher = new AesGcmSecretCipher(base64Key);
        String encrypted = cipher.encrypt("{\"password\":\"secret\"}");
        byte[] bytes = Base64.getDecoder().decode(encrypted);
        bytes[bytes.length - 1] ^= 1;

        assertThrows(IllegalArgumentException.class,
                () -> cipher.decrypt(Base64.getEncoder().encodeToString(bytes)));
    }

    @Test
    void requiresA256BitBase64KeyWhenConfigured() {
        assertThrows(IllegalArgumentException.class, () -> new AesGcmSecretCipher("short"));
    }
}
