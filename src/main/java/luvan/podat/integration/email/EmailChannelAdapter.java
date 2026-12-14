package luvan.podat.integration.email;

import luvan.podat.domain.Channel;
import luvan.podat.domain.Message;
import luvan.podat.integration.MessagingProperties;

import java.util.List;

public interface EmailChannelAdapter {
    List<EmailInboundEnvelope> receive(Channel channel, MessagingProperties.EmailAccount account) throws Exception;
    void acknowledge(Channel channel, MessagingProperties.EmailAccount account, String mailboxUid) throws Exception;
    String send(Channel channel, MessagingProperties.EmailAccount account, Message message) throws Exception;
}
