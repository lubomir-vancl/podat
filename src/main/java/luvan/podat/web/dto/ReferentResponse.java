package luvan.podat.web.dto;

import luvan.podat.domain.ReferentType;

import java.time.Instant;
import java.util.UUID;

public record ReferentResponse(UUID id, String displayName, ReferentType type, String contactAddress,
                               UUID departmentId, String departmentName, boolean active,
                               Instant createdAt, Instant updatedAt) { }
