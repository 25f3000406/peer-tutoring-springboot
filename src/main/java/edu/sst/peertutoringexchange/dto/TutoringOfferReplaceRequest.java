package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record TutoringOfferReplaceRequest(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 2000) String description,
        @NotNull @Size(max = 50) List<@NotBlank @Size(max = 80) String> tags,
        @NotNull @Positive Long ownerId
) {}
