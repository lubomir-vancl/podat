package luvan.podat.service;

import luvan.podat.domain.Operator;
import luvan.podat.repository.OperatorRepository;
import luvan.podat.web.dto.OperatorRequest;
import luvan.podat.web.dto.OperatorResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OperatorService {
    private final OperatorRepository repository;

    public OperatorService(OperatorRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<OperatorResponse> list() {
        return repository.findAllByOrderByDisplayNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OperatorResponse get(UUID id) { return toResponse(find(id)); }

    public OperatorResponse create(OperatorRequest request) {
        repository.findByLoginIdentityIgnoreCase(request.loginIdentity().trim()).ifPresent(existing -> {
            throw new ConflictException("Login identity already exists.");
        });
        Operator operator = new Operator(request.loginIdentity().trim(), request.displayName().trim());
        if (Boolean.FALSE.equals(request.active())) operator.deactivate();
        return toResponse(repository.save(operator));
    }

    public OperatorResponse update(UUID id, OperatorRequest request) {
        Operator operator = find(id);
        repository.findByLoginIdentityIgnoreCase(request.loginIdentity().trim())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> { throw new ConflictException("Login identity already exists."); });
        operator.update(request.loginIdentity().trim(), request.displayName().trim());
        if (request.active() != null) operator.setActive(request.active());
        return toResponse(repository.save(operator));
    }

    public void deactivate(UUID id) { find(id).deactivate(); }

    private Operator find(UUID id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Operator not found: " + id));
    }

    private OperatorResponse toResponse(Operator o) {
        return new OperatorResponse(o.getId(), o.getLoginIdentity(), o.getDisplayName(), o.isActive(),
                o.getCreatedAt(), o.getUpdatedAt());
    }
}
