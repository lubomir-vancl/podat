package luvan.podat.service;

import luvan.podat.domain.Department;
import luvan.podat.repository.DepartmentRepository;
import luvan.podat.web.dto.DepartmentRequest;
import luvan.podat.web.dto.DepartmentResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DepartmentService {
    private final DepartmentRepository repository;

    public DepartmentService(DepartmentRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> list() {
        return repository.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse get(UUID id) { return toResponse(find(id)); }

    public DepartmentResponse create(DepartmentRequest request) {
        repository.findByNameIgnoreCase(request.name().trim()).ifPresent(existing -> {
            throw new ConflictException("Department name already exists.");
        });
        Department department = new Department(request.name().trim(), request.description());
        if (Boolean.FALSE.equals(request.active())) department.deactivate();
        return toResponse(repository.save(department));
    }

    public DepartmentResponse update(UUID id, DepartmentRequest request) {
        Department department = find(id);
        repository.findByNameIgnoreCase(request.name().trim())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> { throw new ConflictException("Department name already exists."); });
        department.update(request.name().trim(), request.description());
        if (request.active() != null) department.setActive(request.active());
        return toResponse(repository.save(department));
    }

    public void deactivate(UUID id) { find(id).deactivate(); }

    private Department find(UUID id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Department not found: " + id));
    }

    private DepartmentResponse toResponse(Department d) {
        return new DepartmentResponse(d.getId(), d.getName(), d.getDescription(), d.isActive(),
                d.getCreatedAt(), d.getUpdatedAt());
    }
}
