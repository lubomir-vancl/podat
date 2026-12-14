package luvan.podat.repository;

import luvan.podat.domain.Referent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReferentRepository extends JpaRepository<Referent, UUID> {
    List<Referent> findAllByOrderByDisplayNameAsc();
    List<Referent> findAllByDepartmentIdAndActiveTrueOrderByDisplayNameAsc(UUID departmentId);
}
