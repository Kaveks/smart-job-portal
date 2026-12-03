
package com.kaveks.jobservice.service;

import com.kaveks.commonlib.dto.jobtag.JobTagActivationRequest;
import com.kaveks.commonlib.dto.jobtag.JobTagRequest;
import com.kaveks.commonlib.dto.jobtag.JobTagResponse;
import com.kaveks.commonlib.dto.jobtag.JobTagUpdateRequest;

import java.util.List;

public interface JobTagService {

    List<JobTagResponse> getAllTags();

    List<JobTagResponse> getActiveTags();

    JobTagResponse getTagById(Long id);

    JobTagResponse createTag(JobTagRequest request);

    JobTagResponse updateTag(Long id, JobTagUpdateRequest request);

    JobTagResponse updateTagActivation(
            Long id,
            JobTagActivationRequest request
    );
}
