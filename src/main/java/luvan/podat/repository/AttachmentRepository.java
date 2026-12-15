package luvan.podat.repository;

import luvan.podat.domain.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.UUID;

@RepositoryRestResource(exported = false)
public interface AttachmentRepository extends JpaRepository<Attachment, UUID> {
    List<Attachment> findAllByMessageIdOrderByCreatedAtAsc(UUID messageId);
}
