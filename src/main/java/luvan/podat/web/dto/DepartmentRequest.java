package luvan.podat.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentRequest(@NotBlank @Size(max = 200) String name,
                                @Size(max = 2000) String description,
                                Boolean active) { }
