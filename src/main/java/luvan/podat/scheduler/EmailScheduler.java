package luvan.podat.scheduler;

import luvan.podat.domain.Channel;
import luvan.podat.domain.ChannelType;
import luvan.podat.integration.email.EmailChannelAccount;
import luvan.podat.integration.email.EmailChannelAdapter;
import luvan.podat.repository.ChannelRepository;
import luvan.podat.service.ChannelRuntimeSettings;
import luvan.podat.service.MessageIngestionService;
import luvan.podat.service.OutboundDispatchService;
import luvan.podat.integration.email.EmailOutboundTransport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


@Component
public class EmailScheduler {
    private static final Logger log = LoggerFactory.getLogger(EmailScheduler.class);

    private final ChannelRepository channels;
    private final ChannelRuntimeSettings settings;
    private final EmailChannelAdapter adapter;
    private final MessageIngestionService ingestion;
    private final OutboundDispatchService dispatch;
    private final EmailOutboundTransport outboundTransport;

    public EmailScheduler(ChannelRepository channels, ChannelRuntimeSettings settings, EmailChannelAdapter adapter,
                          MessageIngestionService ingestion, OutboundDispatchService dispatch,
                          EmailOutboundTransport outboundTransport) {
        this.channels = channels;
        this.settings = settings;
        this.adapter = adapter;
        this.ingestion = ingestion;
        this.dispatch = dispatch;
        this.outboundTransport = outboundTransport;
    }

    @Scheduled(fixedDelayString = "${app.messaging.email.receive-delay-ms:60000}")
    public void receive() {
        for (Channel channel : channels.findAllByActiveTrueAndTypeOrderByNameAsc(ChannelType.EMAIL)) {
            try {
                EmailChannelAccount account = settings.emailAccount(channel);
                if (account.imapHost() == null || account.imapHost().isBlank()) continue;
                int num = 0;
                for (var envelope : adapter.receive(channel, account)) {
                    try {
                        ingestion.ingest(channel.getId(), ChannelType.EMAIL, envelope.message());
                        adapter.acknowledge(channel, account, envelope.mailboxUid());
                        num++;
                    } catch (Exception ex) {
                        log.warn("Could not import email UID {} from channel {}", envelope.mailboxUid(), channel.getName(), ex);
                    }
                }
                if (num > 0) {
                    log.info("{} email(s) received from channel {}", num, channel.getName());
                }
            } catch (Exception ex) {
                log.warn("Could not poll email channel {}", channel.getName(), ex);
            }
        }
    }

    @Scheduled(fixedDelayString = "${app.messaging.email.send-delay-ms:30000}")
    public void send() {
        for (Channel channel : channels.findAllByActiveTrueAndTypeOrderByNameAsc(ChannelType.EMAIL)) {
            try {
                EmailChannelAccount account = settings.emailAccount(channel);
                if (account.smtpHost() == null || account.smtpHost().isBlank()) continue;
                dispatch.queuedMessageIds(channel.getId()).forEach(id ->
                        dispatch.dispatch(id, ChannelType.EMAIL, outboundTransport));
            } catch (Exception ex) {
                log.warn("Could not prepare outbound email channel {}", channel.getName(), ex);
            }
        }
    }
}
