package luvan.podat.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MessageRetryTest {
    @Test
    void marksMessageDeadAfterConfiguredNumberOfRetries() {
        Channel channel = new Channel("test", ChannelType.EMAIL, ChannelPurpose.EXTERNAL, "in@example.test", null);
        Message message = new Message(null, MessageDirection.OUTBOUND, MessageStatus.QUEUED, channel, null,
                null, "recipient@example.test", "subject", "body", null, null, null, null);

        message.recordFailedAttempt("first", 1);
        assertEquals(1, message.getRetryCount());
        assertEquals(MessageStatus.QUEUED, message.getStatus());

        message.recordFailedAttempt("second", 1);
        assertEquals(1, message.getRetryCount());
        assertEquals(MessageStatus.DEAD, message.getStatus());
    }

    @Test
    void successfulSendClearsLastError() {
        Channel channel = new Channel("test", ChannelType.EMAIL, ChannelPurpose.EXTERNAL, "in@example.test", null);
        Message message = new Message(null, MessageDirection.OUTBOUND, MessageStatus.QUEUED, channel, null,
                null, "recipient@example.test", "subject", "body", null, null, null, null);
        message.recordFailedAttempt("temporary", 2);

        message.markSent("external-1", Instant.now());

        assertEquals(MessageStatus.SENT, message.getStatus());
        assertEquals("external-1", message.getExternalMessageId());
        assertEquals(null, message.getLastDeliveryError());
    }
}
