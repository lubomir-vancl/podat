package luvan.podat.integration;

public record InboundAttachment(String fileName, String contentType, Long sizeBytes) { }
