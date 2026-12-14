package luvan.podat.web.dto;

import luvan.podat.domain.MessageDirection;
import luvan.podat.domain.MessageStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MessageDetailResponse(UUID id, UUID caseId, MessageDirection direction, MessageStatus status,
                                    UUID channelId, UUID communicationPartyId, UUID referentId,
                                    String senderAddress, String recipientAddresses, String subject,
                                    String bodyText, String bodyHtml, String messageIdHeader, String inReplyTo,
                                    String threadIdentifier, String externalMessageId, Instant receivedAt,
                                    Instant sentAt, int retryCount, String lastDeliveryError,
                                    List<AttachmentResponse> attachments) { }
