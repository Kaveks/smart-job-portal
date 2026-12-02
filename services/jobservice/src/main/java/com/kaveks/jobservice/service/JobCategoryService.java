package com.kaveks.jobservice.service;

import com.kaveks.commonlib.dto.jobcategory.JobCategoryRequest;
import com.kaveks.commonlib.dto.jobcategory.JobCategoryResponse;
import com.kaveks.commonlib.dto.jobcategory.JobCategoryUpdateRequest;

import java.util.List;

public interface JobCategoryService {
    List<JobCategoryResponse> getAllCategories();

    JobCategoryResponse getCategoryById(Long id);

    List<JobCategoryResponse> getRootCategories();

    List<JobCategoryResponse> getSubcategories(Long parentId);

    JobCategoryResponse createCategory(JobCategoryRequest request);

    JobCategoryResponse updateCategory(Long id, JobCategoryUpdateRequest request);

    void deactivateCategory(Long id);

    void activateCategory(Long id);
}
