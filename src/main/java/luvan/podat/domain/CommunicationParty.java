package luvan.podat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "communication_parties", uniqueConstraints =
        @UniqueConstraint(name = "uk_party_identifier", columnNames = {"identifier_type", "identifier_value"}))
public class CommunicationParty extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(name = "identifier_type", nullable = false, length = 30)
    private PartyIdentifierType identifierType;

    @Column(name = "identifier_value", nullable = false, length = 320)
    private String identifierValue;

    protected CommunicationParty() { }

    public CommunicationParty(PartyIdentifierType identifierType, String identifierValue) {
        this.identifierType = identifierType;
        this.identifierValue = identifierValue;
    }

    public PartyIdentifierType getIdentifierType() { return identifierType; }
    public String getIdentifierValue() { return identifierValue; }
}
