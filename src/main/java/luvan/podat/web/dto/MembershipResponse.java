package luvan.podat.web.dto;

import luvan.podat.domain.MembershipRole;

import java.time.Instant;
import java.util.UUID;

public record MembershipResponse(UUID id, UUID operatorId, String operatorName, UUID departmentId,
                                 String departmentName, MembershipRole role, Instant validFrom,
                                 Instant validTo, boolean active) { }
