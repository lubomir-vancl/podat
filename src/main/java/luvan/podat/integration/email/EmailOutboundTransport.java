package luvan.podat.integration.email;

import luvan.podat.domain.Message;
import luvan.podat.integration.MessagingProperties;
import luvan.podat.integration.OutboundMessageTransport;
import org.springframework.stereotype.Component;

@Component
public class EmailOutboundTransport implements OutboundMessageTransport {
    private final EmailChannelAdapter adapter;
    private final MessagingProperties properties;

    public EmailOutboundTransport(EmailChannelAdapter adapter, MessagingProperties properties) {
        this.adapter = adapter;
        this.properties = properties;
    }

    @Override
    public String send(Message message) throws Exception {
        MessagingProperties.EmailAccount account = properties.getEmailAccounts().get(message.getChannel().getId().toString());
        if (account == null) throw new IllegalStateException("No email settings for channel " + message.getChannel().getId());
        return adapter.send(message.getChannel(), account, message);
    }
}
