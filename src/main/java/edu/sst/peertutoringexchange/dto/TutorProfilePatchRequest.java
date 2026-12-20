package edu.sst.peertutoringexchange.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.*;
import java.util.List;

// A missing field means no change. Explicit JSON null is rejected.
public class TutorProfilePatchRequest {
    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 120)
    public String name;

    @JsonSetter(nulls = Nulls.FAIL)
    @Email @Size(max = 254)
    public String email;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 2000)
    public String bio;

    @JsonSetter(nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    @Size(max = 50)
    public List<@NotBlank @Size(max = 80) String> tags;

}
