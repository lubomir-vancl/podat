package luvan.podat.web.dto;

import luvan.podat.domain.CaseStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CaseDetailResponse(UUID id, CaseStatus status, UUID departmentId, UUID channelId,
                                 UUID communicationPartyId, Instant createdAt, Instant updatedAt,
                                 List<UUID> messageIds, List<CaseEventResponse> events) { }
