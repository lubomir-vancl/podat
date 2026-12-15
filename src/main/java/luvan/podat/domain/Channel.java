package luvan.podat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "channels")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Channel extends BaseEntity {
    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ChannelType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ChannelPurpose purpose;

    @Column(name = "endpoint_identifier", nullable = false, length = 320)
    private String endpointIdentifier;

    @Column(name = "parameters", nullable = false, columnDefinition = "text")
    @ColumnDefault("'{}'")
    private String parameters = "{}";

    @Column(name = "secrets", nullable = false, columnDefinition = "text")
    @ColumnDefault("'{}'")
    @Getter(AccessLevel.NONE)
    private String secrets = "{}";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "default_department_id")
    private Department defaultDepartment;

    @Column(nullable = false)
    private boolean active = true;

    public Channel(String name, ChannelType type, ChannelPurpose purpose, String endpointIdentifier,
                   Department defaultDepartment) {
        this(name, type, purpose, endpointIdentifier, "{}", defaultDepartment);
    }

    public Channel(String name, ChannelType type, ChannelPurpose purpose, String endpointIdentifier,
                   String parameters, Department defaultDepartment) {
        this.name = name;
        this.type = type;
        this.purpose = purpose;
        this.endpointIdentifier = endpointIdentifier;
        this.parameters = parameters;
        this.defaultDepartment = defaultDepartment;
    }

    public void update(String name, ChannelType type, ChannelPurpose purpose, String endpointIdentifier,
                       Department defaultDepartment) {
        update(name, type, purpose, endpointIdentifier, parameters, defaultDepartment);
    }

    public void update(String name, ChannelType type, ChannelPurpose purpose, String endpointIdentifier,
                       String parameters, Department defaultDepartment) {
        this.name = name;
        this.type = type;
        this.purpose = purpose;
        this.endpointIdentifier = endpointIdentifier;
        this.parameters = parameters;
        this.defaultDepartment = defaultDepartment;
    }

    public void replaceSecrets(String encodedSecrets) {
        if (encodedSecrets == null || encodedSecrets.isBlank()) {
            throw new IllegalArgumentException("Encoded channel secrets must not be blank.");
        }
        this.secrets = encodedSecrets;
    }

    public String encryptedSecretsForRuntime() { return secrets; }

    public void deactivate() { active = false; }
    public void activate() { active = true; }
    public void setActive(boolean active) { this.active = active; }
}
