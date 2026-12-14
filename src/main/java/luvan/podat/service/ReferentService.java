package luvan.podat.service;

import luvan.podat.domain.Department;
import luvan.podat.domain.Referent;
import luvan.podat.repository.DepartmentRepository;
import luvan.podat.repository.ReferentRepository;
import luvan.podat.web.dto.ReferentRequest;
import luvan.podat.web.dto.ReferentResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ReferentService {
    private final ReferentRepository repository;
    private final DepartmentRepository departments;

    public ReferentService(ReferentRepository repository, DepartmentRepository departments) {
        this.repository = repository;
        this.departments = departments;
    }

    @Transactional(readOnly = true)
    public List<ReferentResponse> list() { return repository.findAllByOrderByDisplayNameAsc().stream().map(this::toResponse).toList(); }
    @Transactional(readOnly = true)
    public ReferentResponse get(UUID id) { return toResponse(find(id)); }

    public ReferentResponse create(ReferentRequest request) {
        Referent referent = new Referent(request.displayName().trim(), request.type(), request.contactAddress(),
                findDepartment(request.departmentId()));
        if (Boolean.FALSE.equals(request.active())) referent.deactivate();
        return toResponse(repository.save(referent));
    }

    public ReferentResponse update(UUID id, ReferentRequest request) {
        Referent referent = find(id);
        referent.update(request.displayName().trim(), request.type(), request.contactAddress(),
                findDepartment(request.departmentId()));
        if (request.active() != null) referent.setActive(request.active());
        return toResponse(repository.save(referent));
    }

    public void deactivate(UUID id) { find(id).deactivate(); }

    private Referent find(UUID id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Referent not found: " + id));
    }
    private Department findDepartment(UUID id) {
        if (id == null) return null;
        return departments.findById(id).orElseThrow(() -> new NotFoundException("Department not found: " + id));
    }
    private ReferentResponse toResponse(Referent r) {
        Department d = r.getDepartment();
        return new ReferentResponse(r.getId(), r.getDisplayName(), r.getType(), r.getContactAddress(),
                d == null ? null : d.getId(), d == null ? null : d.getName(), r.isActive(), r.getCreatedAt(), r.getUpdatedAt());
    }
}
