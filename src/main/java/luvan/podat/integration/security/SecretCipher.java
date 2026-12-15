package luvan.podat.integration.security;

public interface SecretCipher {
    String type();
    String encrypt(String plaintext);
    String decrypt(String data);
}
