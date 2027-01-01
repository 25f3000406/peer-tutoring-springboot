package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import edu.sst.peertutoringexchange.exception.*;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
                InputRules.text(request.title(), "title", 2, 100),
                InputRules.text(request.description(), "description", 5, 1000),
                owner, InputRules.tags(request.tags()));
        return response(repository.save(offer));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse findAll(int page, int size) {
        return toPage(InputRules.fetchPage(page, size, repository::findAll));
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return response(requireOffer(id));
    }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = requireOffer(id);
        TutorProfile owner = requireOwner(request.ownerId());
        offer.setTitle(InputRules.text(request.title(), "title", 2, 100));
        offer.setDescription(InputRules.text(request.description(), "description", 5, 1000));
        offer.setTags(InputRules.tags(request.tags()));
        offer.setOwner(owner);
        return response(repository.save(offer));
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = requireOffer(id);
        if (request.title != null) offer.setTitle(InputRules.text(request.title, "title", 2, 100));
        if (request.description != null) offer.setDescription(InputRules.text(request.description, "description", 5, 1000));
        if (request.tags != null) offer.setTags(InputRules.tags(request.tags));
        if (request.ownerId != null) offer.setOwner(requireOwner(request.ownerId));
        return response(repository.save(offer));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse searchByTag(String tag, int page, int size) {
        String searchTag = InputRules.searchTag(tag);
        return toPage(InputRules.fetchPage(page, size, paging -> repository.findDistinctByTag(searchTag, paging)));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse findByOwnerId(Long ownerId, int page, int size) {
        requireOwner(ownerId);
        return toPage(InputRules.fetchPage(page, size, paging -> repository.findByOwner_Id(ownerId, paging)));
    }

    private TutoringOffer requireOffer(Long id) {
        InputRules.requireId(id);
        return repository.findById(id).orElseThrow(() ->
                new TutoringOfferNotFoundException(id));
    }

    private TutorProfile requireOwner(Long ownerId) {
        InputRules.requireId(ownerId);
        return profileRepository.findById(ownerId).orElseThrow(() ->
                new TutorProfileNotFoundException(ownerId));
    }

    private TutoringOfferPageResponse toPage(Page<TutoringOffer> results) {
        boolean empty = results.getTotalElements() == 0;
        return new TutoringOfferPageResponse(results.map(this::response).getContent(),
                results.getNumber(), results.getSize(), results.getTotalElements(), results.getTotalPages(),
                empty || results.isFirst(), results.getNumber() >= results.getTotalPages() - 1);
    }

    private TutoringOfferResponse response(TutoringOffer offer) {
        return new TutoringOfferResponse(offer.getId(), offer.getTitle(), offer.getDescription(),
                offer.getTags().stream().sorted().toList(), offer.getOwner().getId());
    }
}
