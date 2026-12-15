package luvan.podat.repository;

import luvan.podat.domain.ChannelType;
import luvan.podat.domain.Message;
import luvan.podat.domain.MessageDirection;
import luvan.podat.domain.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RepositoryRestResource(exported = false)
public interface MessageRepository extends JpaRepository<Message, UUID> {
    List<Message> findAllByOrderByCreatedAtDesc();
    List<Message> findAllByCaseRecordIdOrderByReceivedAtAsc(UUID caseId);
    List<Message> findAllByDirectionAndStatusAndChannelTypeOrderByCreatedAtAsc(
            MessageDirection direction, MessageStatus status, ChannelType channelType);
    List<Message> findAllByDirectionAndStatusAndChannelIdOrderByCreatedAtAsc(
            MessageDirection direction, MessageStatus status, UUID channelId);
    Optional<Message> findByChannelIdAndExternalMessageId(UUID channelId, String externalMessageId);
}
