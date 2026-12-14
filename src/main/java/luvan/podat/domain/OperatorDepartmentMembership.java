package luvan.podat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

@Entity
@Table(name = "operator_department_memberships", uniqueConstraints =
        @UniqueConstraint(name = "uk_membership_operator_department", columnNames = {"operator_id", "department_id"}))
public class OperatorDepartmentMembership extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "operator_id", nullable = false)
    private Operator operator;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private MembershipRole role;

    @Column(name = "valid_from", nullable = false)
    private Instant validFrom;

    @Column(name = "valid_to")
    private Instant validTo;

    @Column(nullable = false)
    private boolean active = true;

    protected OperatorDepartmentMembership() { }

    public OperatorDepartmentMembership(Operator operator, Department department, MembershipRole role) {
        this.operator = operator;
        this.department = department;
        this.role = role;
        this.validFrom = Instant.now();
    }

    public void update(MembershipRole role, Instant validFrom, Instant validTo) {
        this.role = role;
        this.validFrom = validFrom;
        this.validTo = validTo;
    }

    public void update(Operator operator, Department department, MembershipRole role, Instant validFrom, Instant validTo) {
        this.operator = operator;
        this.department = department;
        update(role, validFrom, validTo);
    }

    public void deactivate() { active = false; validTo = Instant.now(); }
    public void activate() { active = true; validTo = null; }
    public void setActive(boolean active) {
        this.active = active;
        if (!active && validTo == null) validTo = Instant.now();
        if (active) validTo = null;
    }
    public Operator getOperator() { return operator; }
    public Department getDepartment() { return department; }
    public MembershipRole getRole() { return role; }
    public Instant getValidFrom() { return validFrom; }
    public Instant getValidTo() { return validTo; }
    public boolean isActive() { return active; }
}
