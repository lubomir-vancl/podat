package luvan.podat.web;

import luvan.podat.service.CaseReadService;
import luvan.podat.web.dto.CaseDetailResponse;
import luvan.podat.web.dto.CaseListResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cases")
public class CaseController {
    private final CaseReadService service;
    public CaseController(CaseReadService service) { this.service = service; }
    @GetMapping public List<CaseListResponse> list() { return service.list(); }
    @GetMapping("/{id}") public CaseDetailResponse get(@PathVariable UUID id) { return service.get(id); }
}
