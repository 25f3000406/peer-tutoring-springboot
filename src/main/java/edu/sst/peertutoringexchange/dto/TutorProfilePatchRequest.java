package edu.sst.peertutoringexchange.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.*;
import java.util.List;

public class TutorProfilePatchRequest {
    @Size(min = 2, max = 100)
    public String name;

    @Email @Size(min = 1, max = 254)
    public String email;

    @Size(min = 5, max = 1000)
    public String bio;

    @Size(max = 10)
    public List<@NotBlank @Size(min = 1, max = 40) String> tags;

    @JsonSetter(nulls = Nulls.FAIL)
    public void setName(String value) {
        name = value.strip();
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setEmail(String value) {
        email = value.strip();
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setBio(String value) {
        bio = value.strip();
    }

    @JsonSetter(nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
    public void setTags(List<String> value) {
        tags = value.stream().map(String::strip).toList();
    }
}
