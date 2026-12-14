package luvan.podat.web.dto;

import luvan.podat.domain.CaseStatus;

import java.time.Instant;
import java.util.UUID;

public record CaseListResponse(UUID id, CaseStatus status, UUID departmentId, UUID channelId,
                               UUID communicationPartyId, Instant createdAt, Instant updatedAt) { }
