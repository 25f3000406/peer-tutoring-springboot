package edu.sst.peertutoringexchange.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.*;
import java.util.List;

// A missing field means no change. Explicit JSON null is rejected.
public class TutoringOfferPatchRequest {
    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 120)
    public String title;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 2000)
    public String description;

    @JsonSetter(nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    @Size(max = 50)
    public List<@NotBlank @Size(max = 80) String> tags;

    @JsonSetter(nulls = Nulls.FAIL)
    @Positive
    public Long ownerId;

}
