package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listings")
public class TutoringOfferController {
    private final TutoringOfferService service;

    public TutoringOfferController(TutoringOfferService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TutoringOfferResponse create(@Valid @RequestBody TutoringOfferCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public TutoringOfferPageResponse findAll(
            @Valid @ModelAttribute PageParameters paging) {
        return service.findAll(paging.getPage(), paging.getSize());
    }

    @GetMapping("/{id}")
    public TutoringOfferResponse findById(@PathVariable @Positive Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public TutoringOfferResponse replace(@PathVariable @Positive Long id,
            @Valid @RequestBody TutoringOfferReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public TutoringOfferResponse patch(@PathVariable @Positive Long id,
            @Valid @RequestBody TutoringOfferPatchRequest request) {
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public TutoringOfferPageResponse searchByTag(
            @RequestParam @NotBlank
            @Pattern(regexp = "(?Us)\\s*\\S(?:.{0,38}\\S)?\\s*", message = "must be 1 to 40 characters after trimming")
            String tag,
            @Valid @ModelAttribute PageParameters paging) {
        return service.searchByTag(tag, paging.getPage(), paging.getSize());
    }

    @GetMapping("/by-owner/{ownerId}")
    public TutoringOfferPageResponse findByOwnerId(
            @PathVariable @Positive Long ownerId,
            @Valid @ModelAttribute PageParameters paging) {
        return service.findByOwnerId(ownerId, paging.getPage(), paging.getSize());
    }
}
