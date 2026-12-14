package luvan.podat.web.dto;

import luvan.podat.domain.EventActorType;

import java.time.Instant;
import java.util.UUID;

public record CaseEventResponse(UUID id, String eventType, EventActorType actorType, UUID actorId,
                                Instant occurredAt, UUID messageId, String dataJson) { }
