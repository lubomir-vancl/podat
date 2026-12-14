package luvan.podat.service;

import luvan.podat.domain.Attachment;
import luvan.podat.domain.Message;
import luvan.podat.repository.AttachmentRepository;
import luvan.podat.repository.MessageRepository;
import luvan.podat.web.dto.AttachmentResponse;
import luvan.podat.web.dto.MessageDetailResponse;
import luvan.podat.web.dto.MessageListResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class MessageReadService {
    private final MessageRepository messages;
    private final AttachmentRepository attachments;

    public MessageReadService(MessageRepository messages, AttachmentRepository attachments) {
        this.messages = messages;
        this.attachments = attachments;
    }

    public List<MessageListResponse> list() { return messages.findAllByOrderByCreatedAtDesc().stream().map(this::summary).toList(); }

    public MessageDetailResponse get(UUID id) {
        Message message = messages.findById(id).orElseThrow(() -> new NotFoundException("Message not found: " + id));
        List<AttachmentResponse> files = attachments.findAllByMessageIdOrderByCreatedAtAsc(id).stream()
                .map(this::attachmentResponse).toList();
        return new MessageDetailResponse(message.getId(),
                message.getCaseRecord() == null ? null : message.getCaseRecord().getId(), message.getDirection(),
                message.getStatus(), message.getChannel().getId(),
                message.getCommunicationParty() == null ? null : message.getCommunicationParty().getId(),
                message.getReferent() == null ? null : message.getReferent().getId(), message.getSenderAddress(),
                message.getRecipientAddresses(), message.getSubject(), message.getBodyText(), message.getBodyHtml(),
                message.getMessageIdHeader(), message.getInReplyTo(), message.getThreadIdentifier(),
                message.getExternalMessageId(), message.getReceivedAt(), message.getSentAt(), message.getRetryCount(),
                message.getLastDeliveryError(), files);
    }

    private MessageListResponse summary(Message m) {
        return new MessageListResponse(m.getId(), m.getCaseRecord() == null ? null : m.getCaseRecord().getId(),
                m.getDirection(), m.getStatus(), m.getChannel().getId(), m.getExternalMessageId(), m.getSubject(),
                m.getReceivedAt(), m.getSentAt(), m.getRetryCount());
    }
    private AttachmentResponse attachmentResponse(Attachment a) {
        return new AttachmentResponse(a.getId(), a.getFileName(), a.getContentType(), a.getSizeBytes(), a.getStorageReference());
    }
}
