package luvan.podat.scheduler;

import luvan.podat.domain.Channel;
import luvan.podat.domain.ChannelType;
import luvan.podat.integration.MessagingProperties;
import luvan.podat.integration.email.EmailChannelAdapter;
import luvan.podat.repository.ChannelRepository;
import luvan.podat.service.MessageIngestionService;
import luvan.podat.service.OutboundDispatchService;
import luvan.podat.integration.email.EmailOutboundTransport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class EmailScheduler {
    private static final Logger log = LoggerFactory.getLogger(EmailScheduler.class);

    private final ChannelRepository channels;
    private final MessagingProperties properties;
    private final EmailChannelAdapter adapter;
    private final MessageIngestionService ingestion;
    private final OutboundDispatchService dispatch;
    private final EmailOutboundTransport outboundTransport;

    public EmailScheduler(ChannelRepository channels, MessagingProperties properties, EmailChannelAdapter adapter,
                          MessageIngestionService ingestion, OutboundDispatchService dispatch,
                          EmailOutboundTransport outboundTransport) {
        this.channels = channels;
        this.properties = properties;
        this.adapter = adapter;
        this.ingestion = ingestion;
        this.dispatch = dispatch;
        this.outboundTransport = outboundTransport;
    }

    @Scheduled(fixedDelayString = "${app.messaging.email.receive-delay-ms:60000}")
    public void receive() {
        for (Channel channel : channels.findAllByActiveTrueAndTypeOrderByNameAsc(ChannelType.EMAIL)) {
            MessagingProperties.EmailAccount account = properties.getEmailAccounts().get(channel.getId().toString());
            if (account == null || account.getImapHost() == null) continue;
            try {
                for (var envelope : adapter.receive(channel, account)) {
                    try {
                        ingestion.ingest(channel.getId(), ChannelType.EMAIL, envelope.message());
                        adapter.acknowledge(channel, account, envelope.mailboxUid());
                    } catch (Exception ex) {
                        log.warn("Could not import email UID {} from channel {}", envelope.mailboxUid(), channel.getId(), ex);
                    }
                }
            } catch (Exception ex) {
                log.warn("Could not poll email channel {}", channel.getId(), ex);
            }
        }
    }

    @Scheduled(fixedDelayString = "${app.messaging.email.send-delay-ms:30000}")
    public void send() {
        properties.getEmailAccounts().keySet().forEach(channelKey -> {
            UUID channelId;
            try { channelId = UUID.fromString(channelKey); }
            catch (IllegalArgumentException ex) { log.warn("Ignoring invalid email channel configuration key {}", channelKey); return; }
            channels.findById(channelId).filter(channel -> channel.getType() == ChannelType.EMAIL).ifPresent(channel ->
                    dispatch.queuedMessageIds(channelId).forEach(id -> dispatch.dispatch(id, ChannelType.EMAIL, outboundTransport)));
        });
    }
}
