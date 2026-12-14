package luvan.podat.integration.email;

import luvan.podat.integration.InboundMessage;

public record EmailInboundEnvelope(String mailboxUid, InboundMessage message) { }
