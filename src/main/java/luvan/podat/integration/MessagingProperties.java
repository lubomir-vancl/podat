package luvan.podat.integration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "app.messaging")
public class MessagingProperties {
    private Map<String, EmailAccount> emailAccounts = new HashMap<>();
    private Map<String, IsdsAccount> isdsAccounts = new HashMap<>();

    public Map<String, EmailAccount> getEmailAccounts() { return emailAccounts; }
    public void setEmailAccounts(Map<String, EmailAccount> emailAccounts) { this.emailAccounts = emailAccounts; }
    public Map<String, IsdsAccount> getIsdsAccounts() { return isdsAccounts; }
    public void setIsdsAccounts(Map<String, IsdsAccount> isdsAccounts) { this.isdsAccounts = isdsAccounts; }

    public static class EmailAccount {
        private String imapHost;
        private int imapPort = 993;
        private String imapProtocol = "imaps";
        private String smtpHost;
        private int smtpPort = 587;
        private String username;
        private String password;

        public String getImapHost() { return imapHost; }
        public void setImapHost(String imapHost) { this.imapHost = imapHost; }
        public int getImapPort() { return imapPort; }
        public void setImapPort(int imapPort) { this.imapPort = imapPort; }
        public String getImapProtocol() { return imapProtocol; }
        public void setImapProtocol(String imapProtocol) { this.imapProtocol = imapProtocol; }
        public String getSmtpHost() { return smtpHost; }
        public void setSmtpHost(String smtpHost) { this.smtpHost = smtpHost; }
        public int getSmtpPort() { return smtpPort; }
        public void setSmtpPort(int smtpPort) { this.smtpPort = smtpPort; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class IsdsAccount {
        private String username;
        private String password;
        private String clientCertificatePath;
        private String clientCertificatePassword;
        private boolean testEnvironment;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getClientCertificatePath() { return clientCertificatePath; }
        public void setClientCertificatePath(String clientCertificatePath) { this.clientCertificatePath = clientCertificatePath; }
        public String getClientCertificatePassword() { return clientCertificatePassword; }
        public void setClientCertificatePassword(String clientCertificatePassword) { this.clientCertificatePassword = clientCertificatePassword; }
        public boolean isTestEnvironment() { return testEnvironment; }
        public void setTestEnvironment(boolean testEnvironment) { this.testEnvironment = testEnvironment; }
    }
}
