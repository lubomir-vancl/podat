package luvan.podat.repository;

import luvan.podat.domain.Operator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

public interface OperatorRepository extends JpaRepository<Operator, UUID> {
    boolean existsByLoginIdentityIgnoreCase(String loginIdentity);
    Optional<Operator> findByLoginIdentityIgnoreCase(String loginIdentity);
    List<Operator> findAllByOrderByDisplayNameAsc();
}
