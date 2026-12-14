package luvan.podat.repository;

import luvan.podat.domain.CaseEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CaseEventRepository extends JpaRepository<CaseEvent, UUID> {
    List<CaseEvent> findAllByCaseRecordIdOrderByOccurredAtAscIdAsc(UUID caseId);
}
