
package com.kaveks.resumeservice.mapper;

import com.kaveks.commonlib.dto.resume.AwardRequest;
import com.kaveks.commonlib.dto.resume.AwardResponse;
import com.kaveks.commonlib.dto.resume.AwardUpdateRequest;
import com.kaveks.resumeservice.model.Award;
import com.kaveks.resumeservice.model.Resume;
import org.springframework.stereotype.Component;

@Component
public class AwardMapper {

    public Award toEntity(
            AwardRequest request,
            Resume resume
    ) {
        return Award.builder()
                .title(request.getTitle().trim())
                .issuingOrganization(request.getIssuingOrganization().trim())
                .issueDate(request.getIssueDate())
                .description(trimToNull(request.getDescription()))
                .displayOrder(
                        request.getDisplayOrder() != null
                                ? request.getDisplayOrder()
                                : 0
                )
                .resume(resume)
                .build();
    }

    public void updateAward(
            Award award,
            AwardUpdateRequest request
    ) {
        if (request.getTitle() != null) {
            award.setTitle(request.getTitle().trim());
        }

        if (request.getIssuingOrganization() != null) {
            award.setIssuingOrganization(
                    request.getIssuingOrganization().trim()
            );
        }

        if (request.getIssueDate() != null) {
            award.setIssueDate(request.getIssueDate());
        }

        if (request.getDescription() != null) {
            award.setDescription(trimToNull(request.getDescription()));
        }

        if (request.getDisplayOrder() != null) {
            award.setDisplayOrder(request.getDisplayOrder());
        }
    }

    public AwardResponse toResponse(Award award) {
        return new AwardResponse(
                award.getId(),
                award.getTitle(),
                award.getIssuingOrganization(),
                award.getIssueDate(),
                award.getDescription(),
                award.getDisplayOrder(),
                award.getCreatedAt(),
                award.getUpdatedAt()
        );
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();

        return trimmed.isEmpty() ? null : trimmed;
    }
}
