package luvan.podat.repository;

import org.junit.jupiter.api.Test;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class RepositoryRestExposureTest {
    @Test
    void noRepositoryIsAutomaticallyExportedBySpringDataRest() {
        List<Class<?>> repositories = List.of(AttachmentRepository.class, CaseEventRepository.class,
                CaseRecordRepository.class, ChannelRepository.class, CommunicationPartyRepository.class,
                DepartmentRepository.class, MessageRepository.class, OperatorDepartmentMembershipRepository.class,
                OperatorRepository.class, ReferentRepository.class);

        repositories.forEach(repository -> {
            RepositoryRestResource annotation = repository.getAnnotation(RepositoryRestResource.class);
            assertNotNull(annotation, repository.getSimpleName());
            assertFalse(annotation.exported(), repository.getSimpleName());
        });
    }
}
