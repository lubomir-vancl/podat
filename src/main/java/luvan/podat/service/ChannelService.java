package luvan.podat.service;

import luvan.podat.domain.Channel;
import luvan.podat.domain.Department;
import tools.jackson.databind.JsonNode;
import luvan.podat.repository.ChannelRepository;
import luvan.podat.repository.DepartmentRepository;
import luvan.podat.web.dto.ChannelRequest;
import luvan.podat.web.dto.ChannelResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ChannelService {
    private final ChannelRepository repository;
    private final DepartmentRepository departments;
    private final ChannelParameterService parameterService;

    public ChannelService(ChannelRepository repository, DepartmentRepository departments,
                          ChannelParameterService parameterService) {
        this.repository = repository;
        this.departments = departments;
        this.parameterService = parameterService;
    }

    @Transactional(readOnly = true)
    public List<ChannelResponse> list() { return repository.findAllByOrderByNameAsc().stream().map(this::toResponse).toList(); }
    @Transactional(readOnly = true)
    public ChannelResponse get(UUID id) { return toResponse(find(id)); }

    public ChannelResponse create(ChannelRequest request) {
        Channel channel = new Channel(request.name().trim(), request.type(), request.purpose(),
                request.endpointIdentifier().trim(), parameterService.serialize(request.type(), request.parameters()),
                findDepartment(request.defaultDepartmentId()));
        if (Boolean.FALSE.equals(request.active())) channel.deactivate();
        return toResponse(repository.save(channel));
    }

    public ChannelResponse update(UUID id, ChannelRequest request) {
        Channel channel = find(id);
        channel.update(request.name().trim(), request.type(), request.purpose(), request.endpointIdentifier().trim(),
                parameterService.serialize(request.type(), request.parameters()), findDepartment(request.defaultDepartmentId()));
        if (request.active() != null) channel.setActive(request.active());
        return toResponse(repository.save(channel));
    }

    public void deactivate(UUID id) { find(id).deactivate(); }

    private Channel find(UUID id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Channel not found: " + id));
    }
    private Department findDepartment(UUID id) {
        if (id == null) return null;
        return departments.findById(id).orElseThrow(() -> new NotFoundException("Department not found: " + id));
    }
    private ChannelResponse toResponse(Channel c) {
        Department d = c.getDefaultDepartment();
        JsonNode parameters = parameterService.parse(c.getParameters());
        return new ChannelResponse(c.getId(), c.getName(), c.getType(), c.getPurpose(), c.getEndpointIdentifier(), parameters,
                d == null ? null : d.getId(), d == null ? null : d.getName(), c.isActive(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
