package luvan.podat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "operators")
public class Operator extends BaseEntity {
    @Column(name = "login_identity", nullable = false, unique = true, length = 320)
    private String loginIdentity;

    @Column(name = "display_name", nullable = false, length = 200)
    private String displayName;

    @Column(nullable = false)
    private boolean active = true;

    protected Operator() { }

    public Operator(String loginIdentity, String displayName) {
        this.loginIdentity = loginIdentity;
        this.displayName = displayName;
    }

    public void update(String loginIdentity, String displayName) {
        this.loginIdentity = loginIdentity;
        this.displayName = displayName;
    }

    public void deactivate() { active = false; }
    public void activate() { active = true; }
    public void setActive(boolean active) { this.active = active; }
    public String getLoginIdentity() { return loginIdentity; }
    public String getDisplayName() { return displayName; }
    public boolean isActive() { return active; }
}
