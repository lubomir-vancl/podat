package luvan.podat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

@Entity
@Table(name = "messages", uniqueConstraints =
        @UniqueConstraint(name = "uk_message_channel_external_id", columnNames = {"channel_id", "external_message_id"}))
public class Message extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id")
    private CaseRecord caseRecord;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MessageDirection direction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MessageStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "channel_id", nullable = false)
    private Channel channel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id")
    private CommunicationParty communicationParty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referent_id")
    private Referent referent;

    @Column(name = "sender_address", length = 500)
    private String senderAddress;

    @Column(name = "recipient_addresses", columnDefinition = "text")
    private String recipientAddresses;

    @Column(length = 1000)
    private String subject;

    @Column(name = "body_text", columnDefinition = "text")
    private String bodyText;

    @Column(name = "body_html", columnDefinition = "text")
    private String bodyHtml;

    @Column(name = "message_id_header", length = 1000)
    private String messageIdHeader;

    @Column(name = "in_reply_to", length = 1000)
    private String inReplyTo;

    @Column(name = "thread_identifier", length = 1000)
    private String threadIdentifier;

    @Column(name = "external_message_id", length = 320)
    private String externalMessageId;

    @Column(name = "received_at")
    private Instant receivedAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "retry_count", nullable = false)
    private int retryCount;

    @Column(name = "last_delivery_error", columnDefinition = "text")
    private String lastDeliveryError;

    protected Message() { }

    public Message(CaseRecord caseRecord, MessageDirection direction, MessageStatus status, Channel channel,
                   CommunicationParty party, String senderAddress, String recipientAddresses, String subject,
                   String bodyText, String bodyHtml, String externalMessageId, Instant receivedAt, Instant sentAt) {
        this.caseRecord = caseRecord;
        this.direction = direction;
        this.status = status;
        this.channel = channel;
        this.communicationParty = party;
        this.senderAddress = senderAddress;
        this.recipientAddresses = recipientAddresses;
        this.subject = subject;
        this.bodyText = bodyText;
        this.bodyHtml = bodyHtml;
        this.externalMessageId = externalMessageId;
        this.receivedAt = receivedAt;
        this.sentAt = sentAt;
    }

    public void markSent(String externalMessageId, Instant sentAt) {
        if (direction != MessageDirection.OUTBOUND || status == MessageStatus.DEAD) {
            throw new IllegalStateException("Only queued outbound messages can be marked sent.");
        }
        status = MessageStatus.SENT;
        this.externalMessageId = externalMessageId;
        this.sentAt = sentAt;
        lastDeliveryError = null;
    }

    public void recordFailedAttempt(String error, int maxRetries) {
        if (direction != MessageDirection.OUTBOUND || status != MessageStatus.QUEUED) {
            throw new IllegalStateException("Only queued outbound messages can be retried.");
        }
        lastDeliveryError = error;
        if (retryCount >= maxRetries) {
            status = MessageStatus.DEAD;
        } else {
            retryCount++;
        }
    }

    public void setThreadHeaders(String messageIdHeader, String inReplyTo, String threadIdentifier) {
        this.messageIdHeader = messageIdHeader;
        this.inReplyTo = inReplyTo;
        this.threadIdentifier = threadIdentifier;
    }

    public void setReferent(Referent referent) { this.referent = referent; }

    public CaseRecord getCaseRecord() { return caseRecord; }
    public MessageDirection getDirection() { return direction; }
    public MessageStatus getStatus() { return status; }
    public Channel getChannel() { return channel; }
    public CommunicationParty getCommunicationParty() { return communicationParty; }
    public Referent getReferent() { return referent; }
    public String getSenderAddress() { return senderAddress; }
    public String getRecipientAddresses() { return recipientAddresses; }
    public String getSubject() { return subject; }
    public String getBodyText() { return bodyText; }
    public String getBodyHtml() { return bodyHtml; }
    public String getMessageIdHeader() { return messageIdHeader; }
    public String getInReplyTo() { return inReplyTo; }
    public String getThreadIdentifier() { return threadIdentifier; }
    public String getExternalMessageId() { return externalMessageId; }
    public Instant getReceivedAt() { return receivedAt; }
    public Instant getSentAt() { return sentAt; }
    public int getRetryCount() { return retryCount; }
    public String getLastDeliveryError() { return lastDeliveryError; }
}
