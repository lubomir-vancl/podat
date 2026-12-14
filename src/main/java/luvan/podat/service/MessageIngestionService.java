package luvan.podat.service;

import luvan.podat.domain.Attachment;
import luvan.podat.domain.Channel;
import luvan.podat.domain.ChannelType;
import luvan.podat.domain.CommunicationParty;
import luvan.podat.domain.Message;
import luvan.podat.domain.MessageDirection;
import luvan.podat.domain.MessageStatus;
import luvan.podat.domain.PartyIdentifierType;
import luvan.podat.integration.InboundMessage;
import luvan.podat.repository.AttachmentRepository;
import luvan.podat.repository.ChannelRepository;
import luvan.podat.repository.CommunicationPartyRepository;
import luvan.podat.repository.MessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class MessageIngestionService {
    private final ChannelRepository channels;
    private final CommunicationPartyRepository parties;
    private final MessageRepository messages;
    private final AttachmentRepository attachments;

    public MessageIngestionService(ChannelRepository channels, CommunicationPartyRepository parties,
                                   MessageRepository messages, AttachmentRepository attachments) {
        this.channels = channels;
        this.parties = parties;
        this.messages = messages;
        this.attachments = attachments;
    }

    public UUID ingest(UUID channelId, ChannelType expectedType, InboundMessage inbound) {
        Channel channel = channels.findById(channelId)
                .orElseThrow(() -> new NotFoundException("Channel not found: " + channelId));
        if (!channel.isActive() || channel.getType() != expectedType) {
            throw new IllegalArgumentException("Channel is inactive or has a different type.");
        }
        if (inbound.externalMessageId() != null) {
            var duplicate = messages.findByChannelIdAndExternalMessageId(channelId, inbound.externalMessageId());
            if (duplicate.isPresent()) return duplicate.get().getId();
        }

        CommunicationParty party = findOrCreateParty(inbound.senderIdentifierType(), inbound.senderIdentifier());
        Instant receivedAt = inbound.receivedAt() == null ? Instant.now() : inbound.receivedAt();
        Message message = new Message(null, MessageDirection.INBOUND, MessageStatus.NEW, channel, party,
                inbound.senderIdentifier(), inbound.recipientAddresses(), inbound.subject(), inbound.bodyText(),
                inbound.bodyHtml(), inbound.externalMessageId(), receivedAt, null);
        message.setThreadHeaders(inbound.messageIdHeader(), inbound.inReplyTo(), inbound.threadIdentifier());
        Message saved = messages.save(message);
        if (inbound.attachments() != null) {
            inbound.attachments().forEach(file -> attachments.save(new Attachment(saved, file.fileName(),
                    file.contentType(), file.sizeBytes(), null)));
        }
        return saved.getId();
    }

    private CommunicationParty findOrCreateParty(PartyIdentifierType type, String value) {
        if (type == null || value == null || value.isBlank()) return null;
        return parties.findByIdentifierTypeAndIdentifierValue(type, value.trim())
                .orElseGet(() -> parties.save(new CommunicationParty(type, value.trim())));
    }
}
