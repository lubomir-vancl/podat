package luvan.podat.web;

import luvan.podat.service.ChannelSecretService;
import luvan.podat.service.ChannelService;
import luvan.podat.domain.ChannelPurpose;
import luvan.podat.domain.ChannelType;
import luvan.podat.web.dto.ChannelResponse;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

class ChannelControllerSecretsTest {
    @Test
    void replacesSecretsAndReturnsNoSecretValues() throws Exception {
        UUID channelId = UUID.randomUUID();
        ChannelService channelService = mock(ChannelService.class);
        ChannelSecretService secretService = mock(ChannelSecretService.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new ChannelController(channelService, secretService)).build();

        mvc.perform(put("/api/channels/{id}/secrets", channelId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"secret-value\"}"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(secretService).replace(channelId, Map.of("password", "secret-value"));
    }

    @Test
    void channelReadResponseIncludesParametersButHasNoSecretsField() throws Exception {
        UUID channelId = UUID.randomUUID();
        ChannelService channelService = mock(ChannelService.class);
        ChannelSecretService secretService = mock(ChannelSecretService.class);
        when(channelService.get(channelId)).thenReturn(new ChannelResponse(channelId, "mail", ChannelType.EMAIL,
                ChannelPurpose.EXTERNAL, "in@example.test", JsonMapper.builder().build().createObjectNode(),
                null, null, true, null, null));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new ChannelController(channelService, secretService)).build();

        mvc.perform(get("/api/channels/{id}", channelId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.parameters").isMap())
                .andExpect(jsonPath("$.secrets").doesNotExist());
    }
}
