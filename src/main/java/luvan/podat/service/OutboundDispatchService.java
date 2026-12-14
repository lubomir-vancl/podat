package luvan.podat.service;

import luvan.podat.domain.ChannelType;
import luvan.podat.domain.Message;
import luvan.podat.domain.MessageDirection;
import luvan.podat.domain.MessageStatus;
import luvan.podat.integration.OutboundMessageTransport;
import luvan.podat.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OutboundDispatchService {
    private final MessageRepository messages;
    private final int maxRetries;

    public OutboundDispatchService(MessageRepository messages,
                                   @Value("${app.messaging.max-retries:3}") int maxRetries) {
        if (maxRetries < 0) throw new IllegalArgumentException("app.messaging.max-retries must be non-negative.");
        this.messages = messages;
        this.maxRetries = maxRetries;
    }

    @Transactional(readOnly = true)
    public List<UUID> queuedMessageIds(ChannelType type) {
        return messages.findAllByDirectionAndStatusAndChannelTypeOrderByCreatedAtAsc(
                        MessageDirection.OUTBOUND, MessageStatus.QUEUED, type).stream()
                .map(Message::getId).toList();
    }

    @Transactional(readOnly = true)
    public List<UUID> queuedMessageIds(UUID channelId) {
        return messages.findAllByDirectionAndStatusAndChannelIdOrderByCreatedAtAsc(
                        MessageDirection.OUTBOUND, MessageStatus.QUEUED, channelId).stream()
                .map(Message::getId).toList();
    }

    @Transactional
    public void dispatch(UUID id, ChannelType expectedType, OutboundMessageTransport transport) {
        Message message = messages.findById(id).orElseThrow(() -> new NotFoundException("Message not found: " + id));
        if (message.getDirection() != MessageDirection.OUTBOUND || message.getStatus() != MessageStatus.QUEUED
                || message.getChannel().getType() != expectedType) return;
        try {
            String externalId = transport.send(message);
            message.markSent(externalId, Instant.now());
        } catch (Exception ex) {
            String error = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
            message.recordFailedAttempt(error, maxRetries);
        }
    }
}
