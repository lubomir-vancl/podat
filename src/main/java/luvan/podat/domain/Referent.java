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
@Table(name = "referents")
public class Referent extends BaseEntity {
    @Column(name = "display_name", nullable = false, length = 200)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReferentType type;

    @Column(name = "contact_address", length = 320)
    private String contactAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @Column(nullable = false)
    private boolean active = true;

    protected Referent() { }

    public Referent(String displayName, ReferentType type, String contactAddress, Department department) {
        this.displayName = displayName;
        this.type = type;
        this.contactAddress = contactAddress;
        this.department = department;
    }

    public void update(String displayName, ReferentType type, String contactAddress, Department department) {
        this.displayName = displayName;
        this.type = type;
        this.contactAddress = contactAddress;
        this.department = department;
    }

    public void deactivate() { active = false; }
    public void activate() { active = true; }
    public void setActive(boolean active) { this.active = active; }
    public String getDisplayName() { return displayName; }
    public ReferentType getType() { return type; }
    public String getContactAddress() { return contactAddress; }
    public Department getDepartment() { return department; }
    public boolean isActive() { return active; }
}
