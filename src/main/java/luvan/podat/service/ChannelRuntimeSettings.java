package luvan.podat.service;

import tools.jackson.databind.JsonNode;
import luvan.podat.domain.Channel;
import luvan.podat.domain.ChannelType;
import luvan.podat.integration.email.EmailChannelAccount;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ChannelRuntimeSettings {
    private final ChannelParameterService parameters;
    private final ChannelSecretService secrets;

    public ChannelRuntimeSettings(ChannelParameterService parameters, ChannelSecretService secrets) {
        this.parameters = parameters;
        this.secrets = secrets;
    }

    public EmailChannelAccount emailAccount(Channel channel) {
        if (channel.getType() != ChannelType.EMAIL) {
            throw new IllegalArgumentException("Channel is not an email channel.");
        }
        JsonNode config = parameters.parse(channel.getParameters());
        Map<String, String> credentials = secrets.read(channel);
        return EmailChannelAccount.from(text(config, "imapHost"), integer(config, "imapPort"),
                text(config, "imapProtocol"), text(config, "smtpHost"), integer(config, "smtpPort"),
                text(config, "smtpProtocol"), bool(config, "smtpStartTls"), text(config, "username"),
                credentials.get("password"));
    }

    private String text(JsonNode config, String key) {
        JsonNode value = config.get(key);
        return value == null || value.isNull() ? null : value.stringValue();
    }

    private Integer integer(JsonNode config, String key) {
        JsonNode value = config.get(key);
        return value == null || value.isNull() ? null : value.intValue();
    }

    private Boolean bool(JsonNode config, String key) {
        JsonNode value = config.get(key);
        return value == null || value.isNull() ? null : value.booleanValue();
    }
}
