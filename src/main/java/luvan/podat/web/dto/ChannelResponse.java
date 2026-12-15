package luvan.podat.web.dto;

import luvan.podat.domain.ChannelPurpose;
import luvan.podat.domain.ChannelType;
import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.UUID;

public record ChannelResponse(UUID id, String name, ChannelType type, ChannelPurpose purpose,
                              String endpointIdentifier, JsonNode parameters, UUID defaultDepartmentId,
                              String defaultDepartmentName, boolean active,
                              Instant createdAt, Instant updatedAt) { }
