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
@Table(name = "cases")
public class CaseRecord extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CaseStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "channel_id", nullable = false, updatable = false)
    private Channel channel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id")
    private CommunicationParty communicationParty;

    protected CaseRecord() { }

    public CaseRecord(CaseStatus status, Department department, Channel channel, CommunicationParty party) {
        this.status = status;
        this.department = department;
        this.channel = channel;
        this.communicationParty = party;
    }

    public CaseStatus getStatus() { return status; }
    public Department getDepartment() { return department; }
    public Channel getChannel() { return channel; }
    public CommunicationParty getCommunicationParty() { return communicationParty; }
}
