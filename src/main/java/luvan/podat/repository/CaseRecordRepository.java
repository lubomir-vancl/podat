package luvan.podat.repository;

import luvan.podat.domain.CaseRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.UUID;

@RepositoryRestResource(exported = false)
public interface CaseRecordRepository extends JpaRepository<CaseRecord, UUID> {
    List<CaseRecord> findAllByOrderByUpdatedAtDesc();
    List<CaseRecord> findAllByDepartmentIdOrderByUpdatedAtDesc(UUID departmentId);
    List<CaseRecord> findAllByCommunicationPartyIdOrderByUpdatedAtDesc(UUID partyId);
}
