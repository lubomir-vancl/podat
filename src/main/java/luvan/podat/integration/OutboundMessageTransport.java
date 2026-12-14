package luvan.podat.integration;

import luvan.podat.domain.Message;

public interface OutboundMessageTransport {
    String send(Message message) throws Exception;
}
