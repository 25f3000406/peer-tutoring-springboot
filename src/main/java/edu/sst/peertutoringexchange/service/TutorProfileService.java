package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.exception.*;
import org.springframework.data.domain.Page;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TutorProfileService {
    private final TutorProfileRepository repository;

    public TutorProfileService(TutorProfileRepository repository) {
        this.repository = repository;
    }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String email = InputRules.email(request.email());
        checkEmail(email, null);
        TutorProfile profile = new TutorProfile(
                InputRules.text(request.name(), "name", 2, 100), email,
                InputRules.text(request.bio(), "bio", 5, 1000), InputRules.tags(request.tags()));
        return response(save(profile));
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse findAll(int page, int size) {
        return toPage(InputRules.fetchPage(page, size, repository::findAll));
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return response(requireProfile(id));
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = requireProfile(id);
        String email = InputRules.email(request.email());
        checkEmail(email, id);
        profile.setName(InputRules.text(request.name(), "name", 2, 100));
        profile.setEmail(email);
        profile.setBio(InputRules.text(request.bio(), "bio", 5, 1000));
        profile.setTags(InputRules.tags(request.tags()));
        return response(save(profile));
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = requireProfile(id);
        if (request.name != null) profile.setName(InputRules.text(request.name, "name", 2, 100));
        if (request.email != null) {
            String email = InputRules.email(request.email);
            checkEmail(email, id);
            profile.setEmail(email);
        }
        if (request.bio != null) profile.setBio(InputRules.text(request.bio, "bio", 5, 1000));
        if (request.tags != null) profile.setTags(InputRules.tags(request.tags));
        return response(save(profile));
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse searchByTag(String tag, int page, int size) {
        String searchTag = InputRules.searchTag(tag);
        return toPage(InputRules.fetchPage(page, size, paging -> repository.findDistinctByTag(searchTag, paging)));
    }

    private TutorProfile requireProfile(Long id) {
        InputRules.requireId(id);
        return repository.findById(id).orElseThrow(() ->
                new TutorProfileNotFoundException(id));
    }

    private void checkEmail(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new DuplicateTutorProfileEmailException();
            }
        });
    }

    private TutorProfile save(TutorProfile profile) {
        try {
            return repository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            // H2 reports unique constraint conflicts with SQL state 23505.
            if (!(ex.getMostSpecificCause() instanceof java.sql.SQLException sql)
                    || !"23505".equals(sql.getSQLState())) {
                throw ex;
            }
            throw new DuplicateTutorProfileEmailException();
        }
    }

    private TutorProfilePageResponse toPage(Page<TutorProfile> results) {
        boolean empty = results.getTotalElements() == 0;
        return new TutorProfilePageResponse(results.map(this::response).getContent(),
                results.getNumber(), results.getSize(), results.getTotalElements(), results.getTotalPages(),
                empty || results.isFirst(), results.getNumber() >= results.getTotalPages() - 1);
    }

    private TutorProfileResponse response(TutorProfile profile) {
        return new TutorProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getBio(), profile.getTags().stream().sorted().toList());
    }
}
