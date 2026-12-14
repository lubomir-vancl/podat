package luvan.podat.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OperatorRequest(@NotBlank @Size(max = 320) String loginIdentity,
                              @NotBlank @Size(max = 200) String displayName,
                              Boolean active) { }
