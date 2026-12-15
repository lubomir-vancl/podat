package luvan.podat.service;

import tools.jackson.databind.ObjectMapper;
import luvan.podat.domain.ChannelType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChannelParameterServiceTest {
    private final ChannelParameterService service = new ChannelParameterService(new ObjectMapper());

    @Test
    void acceptsEmailEndpointParametersAndRoundTripsJson() throws Exception {
        var parameters = new ObjectMapper().readTree("""
                {"imapHost":"imap.example.test","imapPort":993,"smtpHost":"smtp.example.test","username":"inbox"}
                """);

        String serialized = service.serialize(ChannelType.EMAIL, parameters);

        assertEquals(parameters, service.parse(serialized));
    }

    @Test
    void rejectsPasswordsInsideNonSecretParameters() throws Exception {
        var parameters = new ObjectMapper().readTree("""
                {"smtpHost":"smtp.example.test","password":"must-be-in-secrets"}
                """);

        assertThrows(IllegalArgumentException.class, () -> service.serialize(ChannelType.EMAIL, parameters));
    }

    @Test
    void requiresObjectAndValidPort() throws Exception {
        var array = new ObjectMapper().readTree("[]");
        var invalidPort = new ObjectMapper().readTree("{\"imapPort\":70000}");

        assertThrows(IllegalArgumentException.class, () -> service.serialize(ChannelType.EMAIL, array));
        assertThrows(IllegalArgumentException.class, () -> service.serialize(ChannelType.EMAIL, invalidPort));
    }
}
