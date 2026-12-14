package luvan.podat.repository;

import luvan.podat.domain.OperatorDepartmentMembership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OperatorDepartmentMembershipRepository extends JpaRepository<OperatorDepartmentMembership, UUID> {
    List<OperatorDepartmentMembership> findAllByOrderByCreatedAtDesc();
    boolean existsByOperatorIdAndDepartmentId(UUID operatorId, UUID departmentId);
}
