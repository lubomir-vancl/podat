package luvan.podat.integration.security;

import org.springframework.stereotype.Component;

@Component
public class PlainSecretCipher implements SecretCipher {
    @Override public String type() { return "plain"; }
    @Override public String encrypt(String plaintext) { return plaintext; }
    @Override public String decrypt(String data) { return data; }
}
