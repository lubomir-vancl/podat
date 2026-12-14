package luvan.podat.repository;

import luvan.podat.domain.CommunicationParty;
import luvan.podat.domain.PartyIdentifierType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CommunicationPartyRepository extends JpaRepository<CommunicationParty, UUID> {
    Optional<CommunicationParty> findByIdentifierTypeAndIdentifierValue(PartyIdentifierType type, String value);
}
