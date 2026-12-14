package luvan.podat.repository;

import luvan.podat.domain.CaseRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CaseRecordRepository extends JpaRepository<CaseRecord, UUID> {
    List<CaseRecord> findAllByOrderByUpdatedAtDesc();
    List<CaseRecord> findAllByDepartmentIdOrderByUpdatedAtDesc(UUID departmentId);
    List<CaseRecord> findAllByCommunicationPartyIdOrderByUpdatedAtDesc(UUID partyId);
}
