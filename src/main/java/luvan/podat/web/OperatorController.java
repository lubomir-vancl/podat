package luvan.podat.web;

import jakarta.validation.Valid;
import luvan.podat.service.OperatorService;
import luvan.podat.web.dto.OperatorRequest;
import luvan.podat.web.dto.OperatorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/operators")
public class OperatorController {
    private final OperatorService service;
    public OperatorController(OperatorService service) { this.service = service; }
    @GetMapping public List<OperatorResponse> list() { return service.list(); }
    @GetMapping("/{id}") public OperatorResponse get(@PathVariable UUID id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public OperatorResponse create(@Valid @RequestBody OperatorRequest request) { return service.create(request); }
    @PutMapping("/{id}") public OperatorResponse update(@PathVariable UUID id, @Valid @RequestBody OperatorRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id) { service.deactivate(id); }
}
