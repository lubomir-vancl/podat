package luvan.podat.web;

import jakarta.validation.Valid;
import luvan.podat.service.ReferentService;
import luvan.podat.web.dto.ReferentRequest;
import luvan.podat.web.dto.ReferentResponse;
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
@RequestMapping("/api/referents")
public class ReferentController {
    private final ReferentService service;
    public ReferentController(ReferentService service) { this.service = service; }
    @GetMapping public List<ReferentResponse> list() { return service.list(); }
    @GetMapping("/{id}") public ReferentResponse get(@PathVariable UUID id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ReferentResponse create(@Valid @RequestBody ReferentRequest request) { return service.create(request); }
    @PutMapping("/{id}") public ReferentResponse update(@PathVariable UUID id, @Valid @RequestBody ReferentRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id) { service.deactivate(id); }
}
