package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record TutorProfileReplaceRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 2000) String bio,
        @NotNull @Size(max = 50) List<@NotBlank @Size(max = 80) String> tags
) {}
