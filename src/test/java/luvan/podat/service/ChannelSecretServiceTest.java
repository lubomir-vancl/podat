package luvan.podat.service;

import luvan.podat.domain.Channel;
import luvan.podat.domain.ChannelPurpose;
import luvan.podat.domain.ChannelType;
import luvan.podat.integration.security.AesGcmSecretCipher;
import luvan.podat.integration.security.PlainSecretCipher;
import luvan.podat.repository.ChannelRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChannelSecretServiceTest {
    @Test
    void replacesWholeSecretObjectAndStoresOnlyEncryptedJson() {
        UUID channelId = UUID.randomUUID();
        Channel channel = new Channel("mail", ChannelType.EMAIL, ChannelPurpose.EXTERNAL,
                "in@example.test", null);
        ChannelRepository repository = mock(ChannelRepository.class);
        when(repository.findById(channelId)).thenReturn(Optional.of(channel));
        String key = Base64.getEncoder().encodeToString(new byte[32]);
        ChannelSecretService service = new ChannelSecretService(new ObjectMapper(), repository,
                List.of(new PlainSecretCipher(), new AesGcmSecretCipher(key)), "AES-256-GCM");

        service.replace(channelId, Map.of("password", "secret-value"));

        assertTrue(channel.encryptedSecretsForRuntime().startsWith("AES-256-GCM:"));
        assertFalse(channel.encryptedSecretsForRuntime().contains("secret-value"));
        assertEquals(Map.of("password", "secret-value"), service.read(channel));

        service.replace(channelId, Map.of("password", ""));
        assertEquals(Map.of("password", ""), service.read(channel));
    }
}
