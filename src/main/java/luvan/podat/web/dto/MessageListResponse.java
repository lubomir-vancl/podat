package luvan.podat.web.dto;

import luvan.podat.domain.MessageDirection;
import luvan.podat.domain.MessageStatus;

import java.time.Instant;
import java.util.UUID;

public record MessageListResponse(UUID id, UUID caseId, MessageDirection direction, MessageStatus status,
                                  UUID channelId, String externalMessageId, String subject,
                                  Instant receivedAt, Instant sentAt, int retryCount) { }
