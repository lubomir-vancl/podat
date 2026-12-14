package luvan.podat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "channels")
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "default_department_id")
    private Department defaultDepartment;

    @Column(nullable = false)
    private boolean active = true;

    protected Channel() { }

    public Channel(String name, ChannelType type, ChannelPurpose purpose, String endpointIdentifier,
                   Department defaultDepartment) {
        this.name = name;
        this.type = type;
        this.purpose = purpose;
        this.endpointIdentifier = endpointIdentifier;
        this.defaultDepartment = defaultDepartment;
    }

    public void update(String name, ChannelType type, ChannelPurpose purpose, String endpointIdentifier,
                       Department defaultDepartment) {
        this.name = name;
        this.type = type;
        this.purpose = purpose;
        this.endpointIdentifier = endpointIdentifier;
        this.defaultDepartment = defaultDepartment;
    }

    public void deactivate() { active = false; }
    public void activate() { active = true; }
    public void setActive(boolean active) { this.active = active; }
    public String getName() { return name; }
    public ChannelType getType() { return type; }
    public ChannelPurpose getPurpose() { return purpose; }
    public String getEndpointIdentifier() { return endpointIdentifier; }
    public Department getDefaultDepartment() { return defaultDepartment; }
    public boolean isActive() { return active; }
}
