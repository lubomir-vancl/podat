package luvan.podat.integration.email;

import luvan.podat.domain.Message;
import luvan.podat.integration.OutboundMessageTransport;
import luvan.podat.service.ChannelRuntimeSettings;
import org.springframework.stereotype.Component;

@Component
public class EmailOutboundTransport implements OutboundMessageTransport {
    private final EmailChannelAdapter adapter;
    private final ChannelRuntimeSettings settings;

    public EmailOutboundTransport(EmailChannelAdapter adapter, ChannelRuntimeSettings settings) {
        this.adapter = adapter;
        this.settings = settings;
    }

    @Override
    public String send(Message message) throws Exception {
        EmailChannelAccount account = settings.emailAccount(message.getChannel());
        if (account.smtpHost() == null || account.smtpHost().isBlank()) {
            throw new IllegalStateException("SMTP host is not configured for channel " + message.getChannel().getId());
        }
        return adapter.send(message.getChannel(), account, message);
    }
}
