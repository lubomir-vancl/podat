package luvan.podat.integration.email;

import jakarta.mail.Flags;
import jakarta.mail.Folder;
import jakarta.mail.Message.RecipientType;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.Store;
import jakarta.mail.UIDFolder;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.search.FlagTerm;
import luvan.podat.domain.Channel;
import luvan.podat.domain.Message;
import luvan.podat.domain.PartyIdentifierType;
import luvan.podat.integration.InboundAttachment;
import luvan.podat.integration.InboundMessage;
import luvan.podat.integration.MessagingProperties;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

@Component
public class JavaMailChannelAdapter implements EmailChannelAdapter {
    @Override
    public List<EmailInboundEnvelope> receive(Channel channel, MessagingProperties.EmailAccount account) throws Exception {
        Properties properties = new Properties();
        properties.put("mail.store.protocol", account.getImapProtocol());
        properties.put("mail." + account.getImapProtocol() + ".host", account.getImapHost());
        properties.put("mail." + account.getImapProtocol() + ".port", Integer.toString(account.getImapPort()));
        properties.put("mail." + account.getImapProtocol() + ".ssl.enable", "true");
        Session session = Session.getInstance(properties);
        try (Store store = session.getStore(account.getImapProtocol())) {
            store.connect(account.getImapHost(), account.getImapPort(), account.getUsername(), account.getPassword());
            try (Folder folder = store.getFolder("INBOX")) {
                folder.open(Folder.READ_WRITE);
                UIDFolder uidFolder = (UIDFolder) folder;
                long uidValidity = uidFolder.getUIDValidity();
                jakarta.mail.Message[] unseen = folder.search(new FlagTerm(new Flags(Flags.Flag.SEEN), false));
                List<EmailInboundEnvelope> result = new ArrayList<>();
                for (jakarta.mail.Message mail : unseen) {
                    long uid = uidFolder.getUID(mail);
                    String mailboxUid = Long.toString(uid);
                    result.add(new EmailInboundEnvelope(mailboxUid,
                            convert(mail, uidValidity + ":" + mailboxUid)));
                }
                return result;
            }
        }
    }

    @Override
    public void acknowledge(Channel channel, MessagingProperties.EmailAccount account, String mailboxUid) throws Exception {
        Properties properties = new Properties();
        properties.put("mail.store.protocol", account.getImapProtocol());
        properties.put("mail." + account.getImapProtocol() + ".host", account.getImapHost());
        properties.put("mail." + account.getImapProtocol() + ".port", Integer.toString(account.getImapPort()));
        properties.put("mail." + account.getImapProtocol() + ".ssl.enable", "true");
        try (Store store = Session.getInstance(properties).getStore(account.getImapProtocol())) {
            store.connect(account.getImapHost(), account.getImapPort(), account.getUsername(), account.getPassword());
            try (Folder folder = store.getFolder("INBOX")) {
                folder.open(Folder.READ_WRITE);
                jakarta.mail.Message mail = ((UIDFolder) folder).getMessageByUID(Long.parseLong(mailboxUid));
                if (mail != null) mail.setFlag(Flags.Flag.SEEN, true);
            }
        }
    }

    @Override
    public String send(Channel channel, MessagingProperties.EmailAccount account, Message message) throws Exception {
        if (account.getSmtpHost() == null || account.getSmtpHost().isBlank()) {
            throw new IllegalStateException("SMTP host is not configured for channel " + channel.getId());
        }
        Properties properties = new Properties();
        properties.put("mail.smtp.host", account.getSmtpHost());
        properties.put("mail.smtp.port", Integer.toString(account.getSmtpPort()));
        properties.put("mail.smtp.auth", Boolean.toString(account.getUsername() != null));
        properties.put("mail.smtp.starttls.enable", "true");
        Session session = Session.getInstance(properties);
        MimeMessage mail = new MimeMessage(session);
        mail.setFrom(new InternetAddress(channel.getEndpointIdentifier()));
        for (String recipient : message.getRecipientAddresses().split("[;,]")) {
            if (!recipient.isBlank()) mail.addRecipient(RecipientType.TO, new InternetAddress(recipient.trim()));
        }
        mail.setSubject(message.getSubject() == null ? "" : message.getSubject(), "UTF-8");
        if (message.getBodyHtml() != null && !message.getBodyHtml().isBlank()) {
            mail.setContent(message.getBodyHtml(), "text/html; charset=UTF-8");
        } else {
            mail.setText(message.getBodyText() == null ? "" : message.getBodyText(), "UTF-8");
        }
        String messageId = "<" + UUID.randomUUID() + "@podat>";
        mail.setHeader("Message-ID", messageId);
        if (message.getInReplyTo() != null) mail.setHeader("In-Reply-To", message.getInReplyTo());
        mail.saveChanges();
        try (var transport = session.getTransport("smtp")) {
            if (account.getUsername() == null) transport.connect();
            else transport.connect(account.getSmtpHost(), account.getSmtpPort(), account.getUsername(), account.getPassword());
            transport.sendMessage(mail, mail.getAllRecipients());
        }
        return messageId;
    }

    private InboundMessage convert(jakarta.mail.Message mail, String mailboxUid) throws Exception {
        String from = null;
        if (mail.getFrom() != null && mail.getFrom().length > 0) {
            from = mail.getFrom()[0] instanceof InternetAddress address ? address.getAddress() : mail.getFrom()[0].toString();
        }
        String messageId = firstHeader(mail, "Message-ID");
        String inReplyTo = firstHeader(mail, "In-Reply-To");
        String references = firstHeader(mail, "References");
        BodyParts parts = new BodyParts();
        extract(mail, parts);
        Date received = mail.getReceivedDate();
        return new InboundMessage(messageId == null ? mailboxUid : messageId, messageId, inReplyTo, references,
                from, PartyIdentifierType.EMAIL, recipients(mail), mail.getSubject(), parts.text, parts.html,
                received == null ? Instant.now() : received.toInstant(), parts.attachments);
    }

    private String recipients(jakarta.mail.Message message) throws Exception {
        List<String> values = new ArrayList<>();
        for (RecipientType type : List.of(RecipientType.TO, RecipientType.CC, RecipientType.BCC)) {
            var addresses = message.getRecipients(type);
            if (addresses != null) for (var address : addresses) values.add(address.toString());
        }
        return String.join(";", values);
    }

    private String firstHeader(jakarta.mail.Message message, String name) throws Exception {
        String[] values = message.getHeader(name);
        return values == null || values.length == 0 ? null : values[0];
    }

    private void extract(Part part, BodyParts output) throws Exception {
        Object content = part.getContent();
        if (content instanceof Multipart multipart) {
            for (int i = 0; i < multipart.getCount(); i++) extract(multipart.getBodyPart(i), output);
            return;
        }
        String fileName = part.getFileName();
        String disposition = part.getDisposition();
        if (fileName != null || Part.ATTACHMENT.equalsIgnoreCase(disposition)) {
            output.attachments.add(new InboundAttachment(fileName == null ? "attachment" : fileName,
                    part.getContentType(), part.getSize() < 0 ? null : (long) part.getSize()));
        } else if (content instanceof String text) {
            String contentType = part.getContentType().toLowerCase();
            if (contentType.startsWith("text/html")) output.html = text;
            else if (contentType.startsWith("text/plain")) output.text = text;
        }
    }

    private static class BodyParts {
        private String text;
        private String html;
        private final List<InboundAttachment> attachments = new ArrayList<>();
    }
}
