package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
public class TutorProfileController {
    private final TutorProfileService service;

    public TutorProfileController(TutorProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutorProfileResponse create(@Valid @RequestBody TutorProfileCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public TutorProfilePageResponse findAll(
            @Valid @ModelAttribute PageParameters paging) {
        return service.findAll(paging.getPage(), paging.getSize());
    }

    @GetMapping("/{id}")
    public TutorProfileResponse findById(@PathVariable @Positive Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public TutorProfileResponse replace(@PathVariable @Positive Long id,
            @Valid @RequestBody TutorProfileReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public TutorProfileResponse patch(@PathVariable @Positive Long id,
            @Valid @RequestBody TutorProfilePatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public TutorProfilePageResponse searchByTag(
            @RequestParam @NotBlank
            @Pattern(regexp = "(?Us)\\s*\\S(?:.{0,38}\\S)?\\s*", message = "must be 1 to 40 characters after trimming")
            String tag,
            @Valid @ModelAttribute PageParameters paging) {
        return service.searchByTag(tag, paging.getPage(), paging.getSize());
    }
}
