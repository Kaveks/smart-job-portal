
package com.kaveks.resumeservice.mapper;

import com.kaveks.commonlib.dto.resume.AwardResponse;
import com.kaveks.commonlib.dto.resume.CertificationResponse;
import com.kaveks.commonlib.dto.resume.EducationResponse;
import com.kaveks.commonlib.dto.resume.LanguageResponse;
import com.kaveks.commonlib.dto.resume.PersonalInfoResponse;
import com.kaveks.commonlib.dto.resume.PersonalInfoUpdate;
import com.kaveks.commonlib.dto.resume.ProjectResponse;
import com.kaveks.commonlib.dto.resume.ResumeResponse;
import com.kaveks.commonlib.dto.resume.ResumeSkillResponse;
import com.kaveks.commonlib.dto.resume.WorkExperienceResponse;
import com.kaveks.resumeservice.model.PersonalInfo;
import com.kaveks.resumeservice.model.Resume;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ResumeMapper {

    public ResumeResponse toResponse(
            Resume resume,
            List<WorkExperienceResponse> workExperience,
            List<EducationResponse> education,
            List<ResumeSkillResponse> skills,
            List<ProjectResponse> projects,
            List<CertificationResponse> certifications,
            List<AwardResponse> awards,
            List<LanguageResponse> languages
    ) {
        if (resume == null) {
            return null;
        }

        return ResumeResponse.builder()
                .id(resume.getId())
                .title(resume.getTitle())
                .candidateId(resume.getCandidateId())
                .completionScore(resume.getCompletionScore())
                .template(resume.getTemplate())
                .visibility(resume.getVisibility())
                .isDefault(resume.isDefault())
                .personalInfo(toPersonalInfoResponse(resume.getPersonalInfo()))
                .summary(resume.getSummary())
                .workExperience(workExperience)
                .education(education)
                .skills(skills)
                .projects(projects)
                .certifications(certifications)
                .awards(awards)
                .languages(languages)
                .createdAt(resume.getCreatedAt())
                .updatedAt(resume.getUpdatedAt())
                .build();
    }

    public PersonalInfo updatePersonalInfo(
            PersonalInfo existing,
            PersonalInfoUpdate request
    ) {
        if (request == null) {
            return existing;
        }

        if (existing == null) {
            existing = new PersonalInfo();
        }

        if (request.getFirstName() != null) existing.setFirstName(request.getFirstName());
        if (request.getLastName() != null) existing.setLastName(request.getLastName());
        if (request.getHeadline() != null) existing.setHeadline(request.getHeadline());
        if (request.getEmail() != null) existing.setEmail(request.getEmail());
        if (request.getPhone() != null) existing.setPhone(request.getPhone());
        if (request.getCity() != null) existing.setCity(request.getCity());
        if (request.getCountry() != null) existing.setCountry(request.getCountry());
        if (request.getLinkedIn() != null) existing.setLinkedIn(request.getLinkedIn());
        if (request.getGithub() != null) existing.setGithub(request.getGithub());
        if (request.getPortfolio() != null) existing.setPortfolio(request.getPortfolio());
        if (request.getWebsite() != null) existing.setWebsite(request.getWebsite());

        return existing;
    }

    public PersonalInfoResponse toPersonalInfoResponse(
            PersonalInfo personalInfo
    ) {
        if (personalInfo == null) {
            return null;
        }

        return PersonalInfoResponse.builder()
                .firstName(personalInfo.getFirstName())
                .lastName(personalInfo.getLastName())
                .headline(personalInfo.getHeadline())
                .email(personalInfo.getEmail())
                .phone(personalInfo.getPhone())
                .city(personalInfo.getCity())
                .country(personalInfo.getCountry())
                .linkedIn(personalInfo.getLinkedIn())
                .github(personalInfo.getGithub())
                .portfolio(personalInfo.getPortfolio())
                .website(personalInfo.getWebsite())
                .build();
    }
}
