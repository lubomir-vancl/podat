package luvan.podat.integration;

import luvan.podat.domain.PartyIdentifierType;

import java.time.Instant;
import java.util.List;

public record InboundMessage(String externalMessageId, String messageIdHeader, String inReplyTo,
                             String threadIdentifier, String senderIdentifier,
                             PartyIdentifierType senderIdentifierType, String recipientAddresses,
                             String subject, String bodyText, String bodyHtml, Instant receivedAt,
                             List<InboundAttachment> attachments) { }
