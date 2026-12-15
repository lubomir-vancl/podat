package luvan.podat.repository;

import luvan.podat.domain.OperatorDepartmentMembership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.UUID;

@RepositoryRestResource(exported = false)
public interface OperatorDepartmentMembershipRepository extends JpaRepository<OperatorDepartmentMembership, UUID> {
    List<OperatorDepartmentMembership> findAllByOrderByCreatedAtDesc();
    boolean existsByOperatorIdAndDepartmentId(UUID operatorId, UUID departmentId);
}
