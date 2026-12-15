package luvan.podat.service;

import luvan.podat.domain.ChannelPurpose;
import luvan.podat.domain.ChannelType;
import luvan.podat.repository.ChannelRepository;
import luvan.podat.web.dto.ChannelRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestPropertySource(properties = "SECRETS_KEY=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
@Transactional
class ChannelConfigurationPersistenceTest {
    @Autowired private ChannelService channelService;
    @Autowired private ChannelSecretService secretService;
    @Autowired private ChannelRepository channelRepository;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void persistsParametersAndEncryptedSecretsWithoutReturningSecrets() throws Exception {
        var parameters = objectMapper.readTree("""
                {"imapHost":"imap.example.test","imapPort":993,"smtpHost":"smtp.example.test","username":"inbox"}
                """);
        var created = channelService.create(new ChannelRequest("support", ChannelType.EMAIL,
                ChannelPurpose.EXTERNAL, "in@example.test", parameters, null, null));

        secretService.replace(created.id(), java.util.Map.of("password", "mail-secret"));

        var stored = channelRepository.findById(created.id()).orElseThrow();
        var responseJson = objectMapper.writeValueAsString(channelService.get(created.id()));
        var entityJson = objectMapper.writeValueAsString(stored);
        assertEquals(parameters, objectMapper.readTree(stored.getParameters()));
        assertTrue(stored.encryptedSecretsForRuntime().startsWith("AES-256-GCM:"));
        assertFalse(stored.encryptedSecretsForRuntime().contains("mail-secret"));
        assertEquals(java.util.Map.of("password", "mail-secret"), secretService.read(stored));
        assertTrue(responseJson.contains("imapHost"));
        assertFalse(responseJson.contains("secrets"));
        assertFalse(responseJson.contains("mail-secret"));
        assertFalse(entityJson.contains("secrets"));
        assertFalse(entityJson.contains("mail-secret"));
    }
}
