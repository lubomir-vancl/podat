package luvan.podat.service;

import luvan.podat.domain.CaseEvent;
import luvan.podat.domain.CaseRecord;
import luvan.podat.repository.CaseEventRepository;
import luvan.podat.repository.CaseRecordRepository;
import luvan.podat.repository.MessageRepository;
import luvan.podat.web.dto.CaseDetailResponse;
import luvan.podat.web.dto.CaseEventResponse;
import luvan.podat.web.dto.CaseListResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CaseReadService {
    private final CaseRecordRepository cases;
    private final MessageRepository messages;
    private final CaseEventRepository events;

    public CaseReadService(CaseRecordRepository cases, MessageRepository messages, CaseEventRepository events) {
        this.cases = cases;
        this.messages = messages;
        this.events = events;
    }

    public List<CaseListResponse> list() { return cases.findAllByOrderByUpdatedAtDesc().stream().map(this::summary).toList(); }

    public CaseDetailResponse get(UUID id) {
        CaseRecord record = cases.findById(id).orElseThrow(() -> new NotFoundException("Case not found: " + id));
        List<UUID> messageIds = messages.findAllByCaseRecordIdOrderByReceivedAtAsc(id).stream()
                .map(message -> message.getId()).toList();
        List<CaseEventResponse> timeline = events.findAllByCaseRecordIdOrderByOccurredAtAscIdAsc(id).stream()
                .map(this::eventResponse).toList();
        return new CaseDetailResponse(record.getId(), record.getStatus(),
                record.getDepartment() == null ? null : record.getDepartment().getId(), record.getChannel().getId(),
                record.getCommunicationParty() == null ? null : record.getCommunicationParty().getId(),
                record.getCreatedAt(), record.getUpdatedAt(), messageIds, timeline);
    }

    private CaseListResponse summary(CaseRecord record) {
        return new CaseListResponse(record.getId(), record.getStatus(),
                record.getDepartment() == null ? null : record.getDepartment().getId(), record.getChannel().getId(),
                record.getCommunicationParty() == null ? null : record.getCommunicationParty().getId(),
                record.getCreatedAt(), record.getUpdatedAt());
    }

    private CaseEventResponse eventResponse(CaseEvent event) {
        return new CaseEventResponse(event.getId(), event.getEventType(), event.getActorType(), event.getActorId(),
                event.getOccurredAt(), event.getMessage() == null ? null : event.getMessage().getId(), event.getDataJson());
    }
}
