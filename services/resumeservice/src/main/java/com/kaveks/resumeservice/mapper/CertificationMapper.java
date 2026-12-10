package com.kaveks.resumeservice.mapper;

import com.kaveks.commonlib.dto.resume.CertificationRequest;
import com.kaveks.commonlib.dto.resume.CertificationResponse;
import com.kaveks.commonlib.dto.resume.CertificationUpdateRequest;
import com.kaveks.resumeservice.model.Certification;
import com.kaveks.resumeservice.model.Resume;
import org.springframework.stereotype.Component;

@Component
public class CertificationMapper {

    public Certification toEntity(
            CertificationRequest request,
            Resume resume
    ) {
        return Certification.builder()
                .name(request.getName().trim())
                .issuingOrganization(request.getIssuingOrganization().trim())
                .credentialId(trimToNull(request.getCredentialId()))
                .credentialUrl(trimToNull(request.getCredentialUrl()))
                .issueDate(request.getIssueDate())
                .expirationDate(request.getExpirationDate())
                .doesNotExpire(Boolean.TRUE.equals(request.getDoesNotExpire()))
                .description(trimToNull(request.getDescription()))
                .displayOrder(
                        request.getDisplayOrder() != null
                                ? request.getDisplayOrder()
                                : 0
                )
                .resume(resume)
                .build();
    }

    public void updateCertification(
            Certification certification,
            CertificationUpdateRequest request
    ) {
        if (request.getName() != null) {
            certification.setName(request.getName().trim());
        }

        if (request.getIssuingOrganization() != null) {
            certification.setIssuingOrganization(
                    request.getIssuingOrganization().trim()
            );
        }

        if (request.getCredentialId() != null) {
            certification.setCredentialId(
                    trimToNull(request.getCredentialId())
            );
        }

        if (request.getCredentialUrl() != null) {
            certification.setCredentialUrl(
                    trimToNull(request.getCredentialUrl())
            );
        }

        if (request.getIssueDate() != null) {
            certification.setIssueDate(request.getIssueDate());
        }

        if (request.getExpirationDate() != null) {
            certification.setExpirationDate(request.getExpirationDate());
        }

        if (request.getDoesNotExpire() != null) {
            certification.setDoesNotExpire(request.getDoesNotExpire());

            if (Boolean.TRUE.equals(request.getDoesNotExpire())) {
                certification.setExpirationDate(null);
            }
        }

        if (request.getDescription() != null) {
            certification.setDescription(
                    trimToNull(request.getDescription())
            );
        }

        if (request.getDisplayOrder() != null) {
            certification.setDisplayOrder(request.getDisplayOrder());
        }
    }

    public CertificationResponse toResponse(Certification certification) {
        return new CertificationResponse(
                certification.getId(),
                certification.getName(),
                certification.getIssuingOrganization(),
                certification.getCredentialId(),
                certification.getCredentialUrl(),
                certification.getIssueDate(),
                certification.getExpirationDate(),
                certification.getDoesNotExpire(),
                certification.getDescription(),
                certification.getDisplayOrder(),
                certification.getCreatedAt(),
                certification.getUpdatedAt()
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