package luvan.podat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "case_events")
public class CaseEvent extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false)
    private CaseRecord caseRecord;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Enumerated(EnumType.STRING)
    @Column(name = "actor_type", nullable = false, length = 30)
    private EventActorType actorType;

    @Column(name = "actor_id")
    private java.util.UUID actorId;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message_id")
    private Message message;

    @Column(name = "data_json", columnDefinition = "text")
    private String dataJson;

    protected CaseEvent() { }

    public CaseEvent(CaseRecord caseRecord, String eventType, EventActorType actorType,
                     java.util.UUID actorId, Instant occurredAt, Message message, String dataJson) {
        this.caseRecord = caseRecord;
        this.eventType = eventType;
        this.actorType = actorType;
        this.actorId = actorId;
        this.occurredAt = occurredAt;
        this.message = message;
        this.dataJson = dataJson;
    }

    public CaseRecord getCaseRecord() { return caseRecord; }
    public String getEventType() { return eventType; }
    public EventActorType getActorType() { return actorType; }
    public java.util.UUID getActorId() { return actorId; }
    public Instant getOccurredAt() { return occurredAt; }
    public Message getMessage() { return message; }
    public String getDataJson() { return dataJson; }
}
