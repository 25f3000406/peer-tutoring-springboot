package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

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
                InputRules.text(request.name(), "name", 120), email,
                InputRules.text(request.bio(), "bio", 2000), InputRules.tags(request.tags()));
        return response(save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return repository.findAll().stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return response(requireProfile(id));
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = requireProfile(id);
        String email = InputRules.email(request.email());
        checkEmail(email, id);
        profile.setName(InputRules.text(request.name(), "name", 120));
        profile.setEmail(email);
        profile.setBio(InputRules.text(request.bio(), "bio", 2000));
        profile.setTags(InputRules.tags(request.tags()));
        return response(save(profile));
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = requireProfile(id);
        if (request.name != null) profile.setName(InputRules.text(request.name, "name", 120));
        if (request.email != null) {
            String email = InputRules.email(request.email);
            checkEmail(email, id);
            profile.setEmail(email);
        }
        if (request.bio != null) profile.setBio(InputRules.text(request.bio, "bio", 2000));
        if (request.tags != null) profile.setTags(InputRules.tags(request.tags));
        return response(save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        return repository.findDistinctByTag(InputRules.searchTag(tag)).stream().map(this::response).toList();
    }

    private TutorProfile requireProfile(Long id) {
        InputRules.requireId(id);
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found"));
    }

    private void checkEmail(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
            }
        });
    }

    private TutorProfile save(TutorProfile profile) {
        try {
            return repository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            // The database uniqueness constraint protects against concurrent writes.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
        }
    }

    private TutorProfileResponse response(TutorProfile profile) {
        return new TutorProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getBio(), profile.getTags().stream().sorted().toList());
    }
}
