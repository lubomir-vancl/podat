package luvan.podat.web;

import jakarta.validation.Valid;
import luvan.podat.service.ChannelService;
import luvan.podat.service.ChannelSecretService;
import luvan.podat.web.dto.ChannelRequest;
import luvan.podat.web.dto.ChannelResponse;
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
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/channels")
public class ChannelController {
    private final ChannelService service;
    private final ChannelSecretService secretService;
    public ChannelController(ChannelService service, ChannelSecretService secretService) {
        this.service = service;
        this.secretService = secretService;
    }
    @GetMapping public List<ChannelResponse> list() { return service.list(); }
    @GetMapping("/{id}") public ChannelResponse get(@PathVariable UUID id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ChannelResponse create(@Valid @RequestBody ChannelRequest request) { return service.create(request); }
    @PutMapping("/{id}") public ChannelResponse update(@PathVariable UUID id, @Valid @RequestBody ChannelRequest request) {
        return service.update(id, request);
    }
    @PutMapping("/{id}/secrets")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void replaceSecrets(@PathVariable UUID id, @RequestBody Map<String, String> secrets) {
        secretService.replace(id, secrets);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id) { service.deactivate(id); }
}
