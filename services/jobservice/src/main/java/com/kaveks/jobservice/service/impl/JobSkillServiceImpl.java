package com.kaveks.jobservice.service.impl;

import com.kaveks.commonlib.domain.job.SkillCategory;
import com.kaveks.commonlib.dto.jobskill.JobSkillActivationRequest;
import com.kaveks.commonlib.dto.jobskill.JobSkillRequest;
import com.kaveks.commonlib.dto.jobskill.JobSkillResponse;
import com.kaveks.commonlib.dto.jobskill.JobSkillUpdateRequest;
import com.kaveks.jobservice.mapper.JobSkillMapper;
import com.kaveks.jobservice.model.JobSkill;
import com.kaveks.jobservice.repository.JobSkillRepository;
import com.kaveks.jobservice.service.JobSkillService;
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
public class JobSkillServiceImpl implements JobSkillService {

    private final JobSkillRepository jobSkillRepository;
    private final JobSkillMapper jobSkillMapper;

    @Override
    @Transactional(readOnly = true)
    public List<JobSkillResponse> getAllSkills() {
        return jobSkillRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(
                        JobSkill::getName,
                        String.CASE_INSENSITIVE_ORDER
                ))
                .map(jobSkillMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobSkillResponse> getActiveSkills() {
        return jobSkillRepository.findAllByActiveTrueOrderByNameAsc()
                .stream()
                .map(jobSkillMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobSkillResponse> getSkillsByCategory(
            SkillCategory category
    ) {
        if (category == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Skill category is required"
            );
        }

        return jobSkillRepository
                .findAllByCategoryAndActiveTrueOrderByNameAsc(category)
                .stream()
                .map(jobSkillMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public JobSkillResponse getSkillById(Long skillId) {
        JobSkill skill = findSkill(skillId);

        return jobSkillMapper.toResponse(skill);
    }

    @Override
    public JobSkillResponse createSkill(JobSkillRequest request) {
        String name = request.name().trim();

        validateNameUniqueness(name, null);

        String slug = generateSlug(name);
        validateSlugUniqueness(slug, null);

        JobSkill skill = jobSkillMapper.toEntity(request);
        skill.setSlug(slug);

        JobSkill savedSkill = jobSkillRepository.save(skill);

        return jobSkillMapper.toResponse(savedSkill);
    }

    @Override
    public JobSkillResponse updateSkill(
            Long skillId,
            JobSkillUpdateRequest request
    ) {
        JobSkill skill = findSkill(skillId);

        if (request.name() == null && request.category() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one field must be provided for update"
            );
        }

        if (request.name() != null) {
            String newName = request.name().trim();

            if (!newName.equalsIgnoreCase(skill.getName())) {
                validateNameUniqueness(newName, skillId);

                String newSlug = generateSlug(newName);
                validateSlugUniqueness(newSlug, skillId);

                skill.setSlug(newSlug);
            }
        }

        jobSkillMapper.updateEntity(request, skill);

        JobSkill updatedSkill = jobSkillRepository.save(skill);

        return jobSkillMapper.toResponse(updatedSkill);
    }

    @Override
    public JobSkillResponse updateSkillActivation(
            Long skillId,
            JobSkillActivationRequest request
    ) {
        if (request.active() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Active status is required"
            );
        }

        JobSkill skill = findSkill(skillId);

        if (skill.isActive() == request.active()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    request.active()
                            ? "Skill is already active"
                            : "Skill is already inactive"
            );
        }

        skill.setActive(request.active());

        JobSkill updatedSkill = jobSkillRepository.save(skill);

        return jobSkillMapper.toResponse(updatedSkill);
    }

    private JobSkill findSkill(Long skillId) {
        return jobSkillRepository.findById(skillId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Skill not found with ID: " + skillId
                ));
    }

    private void validateNameUniqueness(
            String name,
            Long skillId
    ) {
        boolean exists = skillId == null
                ? jobSkillRepository.existsByNameIgnoreCase(name)
                : jobSkillRepository.existsByNameIgnoreCaseAndIdNot(
                name,
                skillId
        );

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A skill with the name '" + name + "' already exists"
            );
        }
    }

    private void validateSlugUniqueness(
            String slug,
            Long skillId
    ) {
        boolean exists = skillId == null
                ? jobSkillRepository.existsBySlugIgnoreCase(slug)
                : jobSkillRepository.existsBySlugIgnoreCaseAndIdNot(
                slug,
                skillId
        );

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A skill with the generated slug '" + slug
                            + "' already exists"
            );
        }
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
                    "Skill name must contain at least one letter or number"
            );
        }

        return slug;
    }
}

