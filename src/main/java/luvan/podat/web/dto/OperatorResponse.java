package luvan.podat.web.dto;

import java.time.Instant;
import java.util.UUID;

public record OperatorResponse(UUID id, String loginIdentity, String displayName, boolean active,
                               Instant createdAt, Instant updatedAt) { }
