package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class TutoringOfferService {
    private final TutoringOfferRepository repository;
    private final TutorProfileRepository profileRepository;

    public TutoringOfferService(TutoringOfferRepository repository, TutorProfileRepository profileRepository) {
        this.repository = repository;
        this.profileRepository = profileRepository;
    }

    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutorProfile owner = requireOwner(request.ownerId());
        TutoringOffer offer = new TutoringOffer(
                InputRules.text(request.title(), "title", 120),
                InputRules.text(request.description(), "description", 2000),
                owner, InputRules.tags(request.tags()));
        return response(repository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return repository.findAll().stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return response(requireOffer(id));
    }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = requireOffer(id);
        TutorProfile owner = requireOwner(request.ownerId());
        offer.setTitle(InputRules.text(request.title(), "title", 120));
        offer.setDescription(InputRules.text(request.description(), "description", 2000));
        offer.setTags(InputRules.tags(request.tags()));
        offer.setOwner(owner);
        return response(repository.save(offer));
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = requireOffer(id);
        if (request.title != null) offer.setTitle(InputRules.text(request.title, "title", 120));
        if (request.description != null) offer.setDescription(InputRules.text(request.description, "description", 2000));
        if (request.tags != null) offer.setTags(InputRules.tags(request.tags));
        if (request.ownerId != null) offer.setOwner(requireOwner(request.ownerId));
        return response(repository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        return repository.findDistinctByTag(InputRules.searchTag(tag)).stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        requireOwner(ownerId);
        return repository.findByOwner_Id(ownerId).stream().map(this::response).toList();
    }

    private TutoringOffer requireOffer(Long id) {
        InputRules.requireId(id);
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutoring offer not found"));
    }

    private TutorProfile requireOwner(Long ownerId) {
        InputRules.requireId(ownerId);
        return profileRepository.findById(ownerId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found"));
    }

    private TutoringOfferResponse response(TutoringOffer offer) {
        return new TutoringOfferResponse(offer.getId(), offer.getTitle(), offer.getDescription(),
                offer.getTags().stream().sorted().toList(), offer.getOwner().getId());
    }
}
