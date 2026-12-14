package luvan.podat.service;

import luvan.podat.domain.Channel;
import luvan.podat.domain.ChannelPurpose;
import luvan.podat.domain.ChannelType;
import luvan.podat.domain.Message;
import luvan.podat.domain.MessageStatus;
import luvan.podat.domain.PartyIdentifierType;
import luvan.podat.integration.InboundMessage;
import luvan.podat.repository.AttachmentRepository;
import luvan.podat.repository.ChannelRepository;
import luvan.podat.repository.CommunicationPartyRepository;
import luvan.podat.repository.MessageRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MessageIngestionServiceTest {
    @Test
    void importsUnmatchedEmailAsNewWithoutCreatingCase() {
        UUID channelId = UUID.randomUUID();
        Channel channel = new Channel("external", ChannelType.EMAIL, ChannelPurpose.EXTERNAL, "in@example.test", null);
        ChannelRepository channels = mock(ChannelRepository.class);
        CommunicationPartyRepository parties = mock(CommunicationPartyRepository.class);
        MessageRepository messages = mock(MessageRepository.class);
        AttachmentRepository attachments = mock(AttachmentRepository.class);
        when(channels.findById(channelId)).thenReturn(Optional.of(channel));
        when(messages.save(any(Message.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MessageIngestionService service = new MessageIngestionService(channels, parties, messages, attachments);
        InboundMessage inbound = new InboundMessage("imap-42", "<id@example.test>", null, null,
                "sender@example.test", PartyIdentifierType.EMAIL, "in@example.test", "hello", "body", null,
                Instant.now(), List.of());

        service.ingest(channelId, ChannelType.EMAIL, inbound);

        verify(messages).save(org.mockito.ArgumentMatchers.argThat(message ->
                message.getStatus() == MessageStatus.NEW && message.getCaseRecord() == null));
        verify(parties).save(any());
        verify(attachments, never()).save(any());
    }
}
