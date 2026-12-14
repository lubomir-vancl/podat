package luvan.podat.web.dto;

import java.util.UUID;

public record AttachmentResponse(UUID id, String fileName, String contentType, Long sizeBytes,
                                 String storageReference) { }
