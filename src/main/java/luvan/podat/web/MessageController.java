package luvan.podat.web;

import luvan.podat.service.MessageReadService;
import luvan.podat.web.dto.MessageDetailResponse;
import luvan.podat.web.dto.MessageListResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
public class MessageController {
    private final MessageReadService service;
    public MessageController(MessageReadService service) { this.service = service; }
    @GetMapping public List<MessageListResponse> list() { return service.list(); }
    @GetMapping("/{id}") public MessageDetailResponse get(@PathVariable UUID id) { return service.get(id); }
}
