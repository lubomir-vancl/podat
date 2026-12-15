package luvan.podat.repository;

import luvan.podat.domain.Channel;
import luvan.podat.domain.ChannelType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.UUID;

@RepositoryRestResource(exported = false)
public interface ChannelRepository extends JpaRepository<Channel, UUID> {
    List<Channel> findAllByOrderByNameAsc();
    List<Channel> findAllByActiveTrueAndTypeOrderByNameAsc(ChannelType type);
}
