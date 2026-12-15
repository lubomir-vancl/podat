package luvan.podat.integration.email;

public record EmailChannelAccount(String imapHost, int imapPort, String imapProtocol,
                                  String smtpHost, int smtpPort, String smtpProtocol,
                                  boolean smtpStartTls, String username, String password) {
    public static EmailChannelAccount from(String imapHost, Integer imapPort, String imapProtocol,
                                           String smtpHost, Integer smtpPort, String smtpProtocol,
                                           Boolean smtpStartTls, String username, String password) {
        String resolvedSmtpProtocol = smtpProtocol == null ? "smtp" : smtpProtocol;
        return new EmailChannelAccount(imapHost, imapPort == null ? 993 : imapPort,
                imapProtocol == null ? "imaps" : imapProtocol, smtpHost, smtpPort == null ? 587 : smtpPort,
                resolvedSmtpProtocol, smtpStartTls == null ? !"smtps".equals(resolvedSmtpProtocol) : smtpStartTls,
                username, password);
    }
}
