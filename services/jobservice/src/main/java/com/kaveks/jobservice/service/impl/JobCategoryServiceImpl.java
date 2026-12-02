package com.kaveks.jobservice.service.impl;

import com.kaveks.commonlib.dto.jobcategory.JobCategoryRequest;
import com.kaveks.commonlib.dto.jobcategory.JobCategoryResponse;
import com.kaveks.commonlib.dto.jobcategory.JobCategoryUpdateRequest;
import com.kaveks.jobservice.mapper.JobCategoryMapper;
import com.kaveks.jobservice.model.JobCategory;
import com.kaveks.jobservice.repository.JobCategoryRepository;
import com.kaveks.jobservice.service.JobCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class JobCategoryServiceImpl implements JobCategoryService {
    private final JobCategoryRepository jobCategoryRepository;
    private final JobCategoryMapper jobCategoryMapper;
    @Override
    @Transactional(readOnly =true)
    public List<JobCategoryResponse> getAllCategories() {
        return jobCategoryRepository. findAllByActiveTrueOrderByNameAsc()
                .stream()
                .map(jobCategoryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public JobCategoryResponse getCategoryById(Long id) {
        JobCategory category = findActiveCategory(id);

        return jobCategoryMapper.toResponse(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobCategoryResponse> getRootCategories() {
        return  jobCategoryRepository
                .findAllByActiveTrueAndParentIsNullOrderByNameAsc()
                .stream()
                .map(jobCategoryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobCategoryResponse> getSubcategories(Long parentId) {
        findActiveCategory(parentId);

        return jobCategoryRepository
                .findAllByParent_IdAndActiveTrueOrderByNameAsc(parentId)
                .stream()
                .map(jobCategoryMapper::toResponse)
                .toList();
    }

    @Override
    public JobCategoryResponse createCategory(JobCategoryRequest request) {
        String name = request.name().trim();
        validateUniqueness(
                name,
                null,
                UniqueField.NAME
        );

        String slug = generateSlug(name);

        validateUniqueness(
                slug,
                null,
                UniqueField.SLUG
        );
        JobCategory category = jobCategoryMapper.toEntity(request);

        category.setSlug(slug);

        if (request.parentId() != null) {
            category.setParent(findActiveCategory(request.parentId()));
        }

        JobCategory savedCategory = jobCategoryRepository.save(category);

        return jobCategoryMapper.toResponse(savedCategory);
    }

    @Override
    public JobCategoryResponse updateCategory(Long id, JobCategoryUpdateRequest request) {
        JobCategory category = findCategory(id);

        if (request.name() != null) {

            String name = request.name().trim();

            validateUniqueness(
                    name,
                    id,
                    UniqueField.NAME
            );

            String slug = generateSlug(name);

            validateUniqueness(
                    slug,
                    id,
                    UniqueField.SLUG
            );
        }

        jobCategoryMapper.updateEntity(request, category);

        if (request.parentId() != null) {

            JobCategory parent = findActiveCategory(request.parentId());

            validateParentHierarchy(category, parent);

            category.setParent(parent);
        }

        JobCategory updatedCategory = jobCategoryRepository.save(category);

        return jobCategoryMapper.toResponse(updatedCategory);
    }

    @Override
    public void deactivateCategory(Long id) {
        JobCategory category = findCategory(id);

        if (!category.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category is already inactive."
            );
        }

        category.setActive(false);

        jobCategoryRepository.save(category);
    }

    @Override
    public void activateCategory(Long id) {

        JobCategory category = findCategory(id);

        if (category.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category is already active."
            );
        }

        if (category.getParent() != null
                && !category.getParent().isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Activate the parent category first."
            );
        }

        category.setActive(true);

        jobCategoryRepository.save(category);

    }

    // Private helper methods

    private JobCategory findCategory(Long id) {

        return jobCategoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job category not found."
                ));
    }

    private JobCategory findActiveCategory(Long id) {

        return jobCategoryRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active job category not found."
                ));
    }

    private void validateParentHierarchy(
            JobCategory category,
            JobCategory newParent
    ) {

        JobCategory current = newParent;

        while (current != null) {

            if (current.getId().equals(category.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Circular category hierarchy is not allowed."
                );
            }

            current = current.getParent();
        }
    }

    private String generateSlug(String name) {

        String normalized = Normalizer.normalize(
                name,
                Normalizer.Form.NFD
        );

        return normalized
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
    private enum UniqueField {
        NAME,
        SLUG
    }

    private void validateUniqueness(
            String value,
            Long categoryId,
            UniqueField field
    ) {

        boolean exists = switch (field) {
            case NAME -> categoryId == null
                    ? jobCategoryRepository.existsByNameIgnoreCase(value)
                    : jobCategoryRepository.existsByNameIgnoreCaseAndIdNot(value, categoryId);

            case SLUG -> categoryId == null
                    ? jobCategoryRepository.existsBySlugIgnoreCase(value)
                    : jobCategoryRepository.existsBySlugIgnoreCaseAndIdNot(value, categoryId);
        };

        if (exists) {
            String message = switch (field) {
                case NAME -> "A category with this name already exists.";
                case SLUG -> "A category with the generated slug already exists.";
            };

            throw new ResponseStatusException(HttpStatus.CONFLICT, message);
        }
    }
}
