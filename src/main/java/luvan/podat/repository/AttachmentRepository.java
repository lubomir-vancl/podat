package luvan.podat.repository;

import luvan.podat.domain.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AttachmentRepository extends JpaRepository<Attachment, UUID> {
    List<Attachment> findAllByMessageIdOrderByCreatedAtAsc(UUID messageId);
}
