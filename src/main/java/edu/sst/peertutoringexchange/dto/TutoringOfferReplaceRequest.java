package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record TutoringOfferReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String title,
        @NotBlank @Size(min = 5, max = 1000) String description,
        @NotNull @Size(max = 10) List<@NotBlank @Size(min = 1, max = 40) String> tags,
        @NotNull @Positive Long ownerId
) {
    public TutoringOfferReplaceRequest {
        if (title != null) title = title.strip();
        if (description != null) description = description.strip();
        if (tags != null) {
            tags = tags.stream().map(tag -> tag == null ? null : tag.strip()).toList();
        }
    }
}
