package luvan.podat.repository;

import luvan.podat.domain.CaseEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.UUID;

@RepositoryRestResource(exported = false)
public interface CaseEventRepository extends JpaRepository<CaseEvent, UUID> {
    List<CaseEvent> findAllByCaseRecordIdOrderByOccurredAtAscIdAsc(UUID caseId);
}
