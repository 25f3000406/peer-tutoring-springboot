package edu.sst.peertutoringexchange.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.*;
import java.util.List;

public class TutoringOfferPatchRequest {
    @Size(min = 2, max = 100)
    public String title;

    @Size(min = 5, max = 1000)
    public String description;

    @Size(max = 10)
    public List<@NotBlank @Size(min = 1, max = 40) String> tags;

    @Positive
    public Long ownerId;

    @JsonSetter(nulls = Nulls.FAIL)
    public void setTitle(String value) {
        title = value.strip();
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setDescription(String value) {
        description = value.strip();
    }

    @JsonSetter(nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    public void setTags(List<String> value) {
        tags = value.stream().map(String::strip).toList();
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setOwnerId(Long value) {
        ownerId = value;
    }
}
