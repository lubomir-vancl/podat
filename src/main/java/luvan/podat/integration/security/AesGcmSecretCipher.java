package luvan.podat.integration.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class AesGcmSecretCipher implements SecretCipher {
    private static final int NONCE_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final String TRANS = "AES/GCM/NoPadding";
    private static final String ALGORITHM = "AES";

    private final byte[] key;
    private final SecureRandom secureRandom = new SecureRandom();

    public AesGcmSecretCipher(@Value("${SECRETS_KEY:}") String base64Key) {
        if (base64Key == null || base64Key.isBlank()) {
            this.key = null;
            return;
        }
        try {
            byte[] decoded = Base64.getDecoder().decode(base64Key);
            if (decoded.length != 32) {
                throw new IllegalArgumentException("SECRETS_KEY must be Base64 encoding of exactly 32 random bytes.");
            }
            this.key = decoded;
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("SECRETS_KEY must be valid Base64 encoding of a 256-bit key.");
        }
    }

    @Override public String type() { return "AES-256-GCM"; }

    @Override
    public String encrypt(String plaintext) {
        requireKey();
        byte[] nonce = new byte[NONCE_LENGTH];
        secureRandom.nextBytes(nonce);
        try {
            Cipher cipher = Cipher.getInstance(TRANS);
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, ALGORITHM), new GCMParameterSpec(TAG_LENGTH_BITS, nonce));
            byte[] encrypted = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            ByteBuffer payload = ByteBuffer.allocate(nonce.length + encrypted.length);
            payload.put(nonce).put(encrypted);
            return Base64.getEncoder().encodeToString(payload.array());
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Could not encrypt channel secrets.", ex);
        }
    }

    @Override
    public String decrypt(String data) {
        requireKey();
        try {
            byte[] payload = Base64.getDecoder().decode(data);
            if (payload.length <= NONCE_LENGTH + TAG_LENGTH_BITS / 8) {
                throw new IllegalArgumentException("Encrypted channel secret payload is invalid.");
            }
            ByteBuffer buffer = ByteBuffer.wrap(payload);
            byte[] nonce = new byte[NONCE_LENGTH];
            buffer.get(nonce);
            byte[] encrypted = new byte[buffer.remaining()];
            buffer.get(encrypted);
            Cipher cipher = Cipher.getInstance(TRANS);
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, ALGORITHM), new GCMParameterSpec(TAG_LENGTH_BITS, nonce));
            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new IllegalArgumentException("Could not decrypt channel secrets.");
        }
    }

    private void requireKey() {
        if (key == null) {
            throw new IllegalStateException("SECRETS_KEY must be configured to use AES-256-GCM.");
        }
    }
}
