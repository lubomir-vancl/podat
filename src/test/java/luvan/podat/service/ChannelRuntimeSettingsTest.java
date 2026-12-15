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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class ChannelRuntimeSettingsTest {
    @Test
    void buildsEmailConnectionSettingsFromChannelJsonAndEncryptedSecrets() {
        ObjectMapper mapper = new ObjectMapper();
        String key = Base64.getEncoder().encodeToString(new byte[32]);
        ChannelSecretService secretService = new ChannelSecretService(mapper, mock(ChannelRepository.class),
                List.of(new PlainSecretCipher(), new AesGcmSecretCipher(key)), "AES-256-GCM");
        Channel channel = new Channel("support", ChannelType.EMAIL, ChannelPurpose.EXTERNAL, "in@example.test",
                "{\"imapHost\":\"imap.example.test\",\"imapPort\":993,\"smtpHost\":\"smtp.example.test\","
                        + "\"smtpPort\":465,\"smtpProtocol\":\"smtps\",\"username\":\"mailbox\"}", null);
        channel.replaceSecrets("AES-256-GCM:" + new AesGcmSecretCipher(key).encrypt("{\"password\":\"mail-secret\"}"));

        var settings = new ChannelRuntimeSettings(new ChannelParameterService(mapper), secretService)
                .emailAccount(channel);

        assertEquals("imap.example.test", settings.imapHost());
        assertEquals("imaps", settings.imapProtocol());
        assertEquals(993, settings.imapPort());
        assertEquals("smtp.example.test", settings.smtpHost());
        assertEquals(465, settings.smtpPort());
        assertEquals("smtps", settings.smtpProtocol());
        assertEquals(false, settings.smtpStartTls());
        assertEquals("mailbox", settings.username());
        assertEquals("mail-secret", settings.password());
    }
}
