package luvan.podat.repository;

import luvan.podat.domain.CommunicationParty;
import luvan.podat.domain.PartyIdentifierType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.Optional;
import java.util.UUID;

@RepositoryRestResource(exported = false)
public interface CommunicationPartyRepository extends JpaRepository<CommunicationParty, UUID> {
    Optional<CommunicationParty> findByIdentifierTypeAndIdentifierValue(PartyIdentifierType type, String value);
}
