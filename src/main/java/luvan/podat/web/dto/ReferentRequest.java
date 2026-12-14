package luvan.podat.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import luvan.podat.domain.ReferentType;

import java.util.UUID;

public record ReferentRequest(@NotBlank @Size(max = 200) String displayName,
                              @NotNull ReferentType type,
                              @Size(max = 320) String contactAddress,
                              UUID departmentId,
                              Boolean active) { }
