package luvan.podat.web.dto;

import jakarta.validation.constraints.NotNull;
import luvan.podat.domain.MembershipRole;

import java.time.Instant;
import java.util.UUID;

public record MembershipRequest(@NotNull UUID operatorId, @NotNull UUID departmentId,
                                @NotNull MembershipRole role, Instant validFrom, Instant validTo,
                                Boolean active) { }
