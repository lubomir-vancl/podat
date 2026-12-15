package luvan.podat.service;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import luvan.podat.domain.Channel;
import luvan.podat.integration.security.SecretCipher;
import luvan.podat.repository.ChannelRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ChannelSecretService {
    private final ObjectMapper objectMapper;
    private final ChannelRepository channels;
    private final Map<String, SecretCipher> ciphers;
    private final String activeCipherType;

    public ChannelSecretService(ObjectMapper objectMapper, ChannelRepository channels, List<SecretCipher> ciphers,
                                @Value("${SECRETS_CIPHER:AES-256-GCM}") String activeCipherType) {
        this.objectMapper = objectMapper;
        this.channels = channels;
        this.ciphers = ciphers.stream().collect(Collectors.toUnmodifiableMap(SecretCipher::type, Function.identity()));
        if (!this.ciphers.containsKey(activeCipherType)) {
            throw new IllegalArgumentException("Unsupported SECRETS_CIPHER value.");
        }
        this.activeCipherType = activeCipherType;
    }

    @Transactional
    public void replace(UUID channelId, Map<String, String> secrets) {
        if (secrets == null || secrets.entrySet().stream()
                .anyMatch(entry -> entry.getKey() == null || entry.getKey().isBlank() || entry.getValue() == null)) {
            throw new IllegalArgumentException("Channel secrets must be a JSON object with non-null string values.");
        }
        Channel channel = channels.findById(channelId)
                .orElseThrow(() -> new NotFoundException("Channel not found: " + channelId));
        try {
            String json = objectMapper.writeValueAsString(secrets);
            SecretCipher cipher = ciphers.get(activeCipherType);
            channel.replaceSecrets(cipher.type() + ":" + cipher.encrypt(json));
        } catch (JacksonException ex) {
            throw new IllegalArgumentException("Channel secrets could not be encoded as JSON.");
        }
    }

    @Transactional(readOnly = true)
    public Map<String, String> read(Channel channel) {
        String encoded = channel.encryptedSecretsForRuntime();
        if (encoded == null || encoded.isBlank() || "{}".equals(encoded)) return Map.of();
        int separator = encoded.indexOf(':');
        if (separator <= 0) throw new IllegalStateException("Stored channel secrets have an invalid format.");
        String type = encoded.substring(0, separator);
        SecretCipher cipher = ciphers.get(type);
        if (cipher == null) throw new IllegalStateException("Stored channel secrets use an unsupported cipher.");
        try {
            return objectMapper.readValue(cipher.decrypt(encoded.substring(separator + 1)),
                    new TypeReference<>() { });
        } catch (JacksonException ex) {
            throw new IllegalStateException("Stored channel secrets are invalid JSON.");
        }
    }
}
