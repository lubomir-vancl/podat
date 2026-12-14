package luvan.podat.service;

import luvan.podat.domain.Department;
import luvan.podat.domain.Operator;
import luvan.podat.domain.OperatorDepartmentMembership;
import luvan.podat.repository.DepartmentRepository;
import luvan.podat.repository.OperatorDepartmentMembershipRepository;
import luvan.podat.repository.OperatorRepository;
import luvan.podat.web.dto.MembershipRequest;
import luvan.podat.web.dto.MembershipResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class MembershipService {
    private final OperatorDepartmentMembershipRepository repository;
    private final OperatorRepository operators;
    private final DepartmentRepository departments;

    public MembershipService(OperatorDepartmentMembershipRepository repository, OperatorRepository operators,
                             DepartmentRepository departments) {
        this.repository = repository;
        this.operators = operators;
        this.departments = departments;
    }

    @Transactional(readOnly = true)
    public List<MembershipResponse> list() {
        return repository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MembershipResponse get(UUID id) { return toResponse(find(id)); }

    public MembershipResponse create(MembershipRequest request) {
        if (repository.existsByOperatorIdAndDepartmentId(request.operatorId(), request.departmentId())) {
            throw new ConflictException("Membership already exists for operator and department.");
        }
        Instant from = request.validFrom() == null ? Instant.now() : request.validFrom();
        validateValidity(from, request.validTo());
        OperatorDepartmentMembership m = new OperatorDepartmentMembership(
                findOperator(request.operatorId()), findDepartment(request.departmentId()), request.role());
        m.update(request.role(), from, request.validTo());
        if (Boolean.FALSE.equals(request.active())) m.setActive(false);
        return toResponse(repository.save(m));
    }

    public MembershipResponse update(UUID id, MembershipRequest request) {
        OperatorDepartmentMembership m = find(id);
        if (!m.getOperator().getId().equals(request.operatorId()) ||
                !m.getDepartment().getId().equals(request.departmentId())) {
            if (repository.existsByOperatorIdAndDepartmentId(request.operatorId(), request.departmentId())) {
                throw new ConflictException("Membership already exists for operator and department.");
            }
        }
        Instant from = request.validFrom() == null ? m.getValidFrom() : request.validFrom();
        validateValidity(from, request.validTo());
        m.update(findOperator(request.operatorId()), findDepartment(request.departmentId()),
                request.role(), from, request.validTo());
        if (request.active() != null) m.setActive(request.active());
        return toResponse(m);
    }

    public void deactivate(UUID id) { find(id).deactivate(); }

    private void validateValidity(Instant from, Instant to) {
        if (to != null && to.isBefore(from)) throw new IllegalArgumentException("validTo must not be before validFrom.");
    }

    private OperatorDepartmentMembership find(UUID id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Membership not found: " + id));
    }
    private Operator findOperator(UUID id) {
        return operators.findById(id).orElseThrow(() -> new NotFoundException("Operator not found: " + id));
    }
    private Department findDepartment(UUID id) {
        return departments.findById(id).orElseThrow(() -> new NotFoundException("Department not found: " + id));
    }
    private MembershipResponse toResponse(OperatorDepartmentMembership m) {
        return new MembershipResponse(m.getId(), m.getOperator().getId(), m.getOperator().getDisplayName(),
                m.getDepartment().getId(), m.getDepartment().getName(), m.getRole(), m.getValidFrom(),
                m.getValidTo(), m.isActive());
    }
}
