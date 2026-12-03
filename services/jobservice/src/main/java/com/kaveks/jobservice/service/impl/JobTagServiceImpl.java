
package com.kaveks.jobservice.service.impl;

import com.kaveks.commonlib.dto.jobtag.JobTagActivationRequest;
import com.kaveks.commonlib.dto.jobtag.JobTagRequest;
import com.kaveks.commonlib.dto.jobtag.JobTagResponse;
import com.kaveks.commonlib.dto.jobtag.JobTagUpdateRequest;
import com.kaveks.jobservice.mapper.JobTagMapper;
import com.kaveks.jobservice.model.JobTag;
import com.kaveks.jobservice.repository.JobTagRepository;
import com.kaveks.jobservice.service.JobTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class JobTagServiceImpl implements JobTagService {

    private final JobTagRepository jobTagRepository;
    private final JobTagMapper jobTagMapper;

    @Override
    @Transactional(readOnly = true)
    public List<JobTagResponse> getAllTags() {
        return jobTagRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(
                        JobTag::getName,
                        String.CASE_INSENSITIVE_ORDER
                ))
                .map(jobTagMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobTagResponse> getActiveTags() {
        return jobTagRepository.findAllByActiveTrue()
                .stream()
                .sorted(Comparator.comparing(
                        JobTag::getName,
                        String.CASE_INSENSITIVE_ORDER
                ))
                .map(jobTagMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public JobTagResponse getTagById(Long tagId) {
        JobTag tag = findTag(tagId);

        return jobTagMapper.toResponse(tag);
    }

    @Override
    public JobTagResponse createTag(JobTagRequest request) {
        String name = normalizeName(request.name());

        validateNameUniqueness(name, null);

        String slug = generateSlug(name);
        validateSlugUniqueness(slug, null);

        JobTag tag = jobTagMapper.toEntity(request);
        tag.setSlug(slug);

        JobTag savedTag = jobTagRepository.save(tag);

        return jobTagMapper.toResponse(savedTag);
    }

    @Override
    public JobTagResponse updateTag(
            Long tagId,
            JobTagUpdateRequest request
    ) {
        JobTag tag = findTag(tagId);

        if (request.name() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one field must be provided for update"
            );
        }

        String newName = normalizeName(request.name());

        if (newName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tag name cannot be blank"
            );
        }

        if (!newName.equalsIgnoreCase(tag.getName())) {
            validateNameUniqueness(newName, tagId);

            String newSlug = generateSlug(newName);
            validateSlugUniqueness(newSlug, tagId);

            tag.setSlug(newSlug);
        }

        jobTagMapper.updateEntity(request, tag);

        JobTag updatedTag = jobTagRepository.save(tag);

        return jobTagMapper.toResponse(updatedTag);
    }

    @Override
    public JobTagResponse updateTagActivation(
            Long tagId,
            JobTagActivationRequest request
    ) {
        if (request.active() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Active status is required"
            );
        }

        JobTag tag = findTag(tagId);

        if (tag.isActive() == request.active()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    request.active()
                            ? "Tag is already active"
                            : "Tag is already inactive"
            );
        }

        tag.setActive(request.active());

        JobTag updatedTag = jobTagRepository.save(tag);

        return jobTagMapper.toResponse(updatedTag);
    }

    private JobTag findTag(Long tagId) {
        return jobTagRepository.findById(tagId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tag not found with ID: " + tagId
                ));
    }

    private void validateNameUniqueness(
            String name,
            Long tagId
    ) {
        boolean exists = tagId == null
                ? jobTagRepository.existsByNameIgnoreCase(name)
                : jobTagRepository.existsByNameIgnoreCaseAndIdNot(
                name,
                tagId
        );

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A tag with the name '" + name + "' already exists"
            );
        }
    }

    private void validateSlugUniqueness(
            String slug,
            Long tagId
    ) {
        boolean exists = tagId == null
                ? jobTagRepository.existsBySlugIgnoreCase(slug)
                : jobTagRepository.existsBySlugIgnoreCaseAndIdNot(
                slug,
                tagId
        );

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A tag with the generated slug '" + slug
                            + "' already exists"
            );
        }
    }

    private String normalizeName(String name) {
        return name.trim().replaceAll("\\s+", " ");
    }

    private String generateSlug(String value) {
        String normalized = Normalizer.normalize(
                value,
                Normalizer.Form.NFD
        );

        String slug = normalized
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        if (slug.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tag name must contain at least one letter or number"
            );
        }

        return slug;
    }
}
