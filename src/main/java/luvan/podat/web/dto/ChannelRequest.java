package luvan.podat.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import luvan.podat.domain.ChannelPurpose;
import luvan.podat.domain.ChannelType;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

public record ChannelRequest(@NotBlank @Size(max = 200) String name,
                             @NotNull ChannelType type,
                             @NotNull ChannelPurpose purpose,
                             @NotBlank @Size(max = 320) String endpointIdentifier,
                             JsonNode parameters,
                             UUID defaultDepartmentId,
                             Boolean active) { }
