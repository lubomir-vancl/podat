package luvan.podat.repository;

import luvan.podat.domain.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

@RepositoryRestResource(exported = false)
public interface DepartmentRepository extends JpaRepository<Department, UUID> {
    boolean existsByNameIgnoreCase(String name);
    Optional<Department> findByNameIgnoreCase(String name);
    List<Department> findAllByOrderByNameAsc();
}
