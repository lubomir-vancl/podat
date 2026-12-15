package luvan.podat.integration.email;

import luvan.podat.domain.Channel;
import luvan.podat.domain.Message;

import java.util.List;

public interface EmailChannelAdapter {
    List<EmailInboundEnvelope> receive(Channel channel, EmailChannelAccount account) throws Exception;
    void acknowledge(Channel channel, EmailChannelAccount account, String mailboxUid) throws Exception;
    String send(Channel channel, EmailChannelAccount account, Message message) throws Exception;
}
