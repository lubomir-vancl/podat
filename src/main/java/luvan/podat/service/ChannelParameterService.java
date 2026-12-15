package luvan.podat.service;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import luvan.podat.domain.ChannelType;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Service
public class ChannelParameterService {
    private static final Map<String, Class<?>> EMAIL_PARAMETERS = Map.of(
            "imapHost", String.class,
            "imapPort", Integer.class,
            "imapProtocol", String.class,
            "smtpHost", String.class,
            "smtpPort", Integer.class,
            "smtpProtocol", String.class,
            "smtpStartTls", Boolean.class,
            "username", String.class);
    private static final Map<String, Class<?>> DATA_BOX_PARAMETERS = Map.of(
            "username", String.class,
            "clientCertificatePath", String.class,
            "testEnvironment", Boolean.class);

    private final ObjectMapper objectMapper;

    public ChannelParameterService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String serialize(ChannelType type, JsonNode parameters) {
        JsonNode value = parameters == null ? objectMapper.createObjectNode() : parameters;
        if (!value.isObject()) {
            throw new IllegalArgumentException("Channel parameters must be a JSON object.");
        }
        Map<String, Class<?>> allowed = allowedParameters(type);
        value.properties().forEach(entry -> validateParameter(entry.getKey(), entry.getValue(), allowed));
        return value.toString();
    }

    public JsonNode parse(String parameters) {
        try {
            JsonNode parsed = objectMapper.readTree(parameters);
            if (parsed == null || !parsed.isObject()) {
                throw new IllegalStateException("Stored channel parameters are not a JSON object.");
            }
            return parsed;
        } catch (JacksonException ex) {
            throw new IllegalStateException("Stored channel parameters are invalid JSON.", ex);
        }
    }

    private Map<String, Class<?>> allowedParameters(ChannelType type) {
        return switch (type) {
            case EMAIL -> EMAIL_PARAMETERS;
            case DATA_BOX -> DATA_BOX_PARAMETERS;
        };
    }

    private void validateParameter(String name, JsonNode value, Map<String, Class<?>> allowed) {
        Class<?> expected = allowed.get(name);
        if (expected == null) {
            throw new IllegalArgumentException("Unsupported channel parameter: " + name);
        }
        boolean valid = expected == String.class ? value.isString()
                : expected == Integer.class ? value.isIntegralNumber() && value.canConvertToInt()
                : value.isBoolean();
        if (!valid) {
            throw new IllegalArgumentException("Channel parameter has an invalid value type: " + name);
        }
        if (expected == Integer.class && (value.intValue() < 1 || value.intValue() > 65535)) {
            throw new IllegalArgumentException("Channel port must be between 1 and 65535: " + name);
        }
        if ("imapProtocol".equals(name) && !Set.of("imap", "imaps").contains(value.stringValue())) {
            throw new IllegalArgumentException("imapProtocol must be imap or imaps.");
        }
        if ("smtpProtocol".equals(name) && !Set.of("smtp", "smtps").contains(value.stringValue())) {
            throw new IllegalArgumentException("smtpProtocol must be smtp or smtps.");
        }
    }
}
