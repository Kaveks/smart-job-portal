
package com.kaveks.resumeservice.service.impl;

import com.kaveks.commonlib.domain.resume.ResumeTemplate;
import com.kaveks.commonlib.domain.resume.ResumeVisibility;
import com.kaveks.commonlib.dto.resume.PersonalInfoUpdate;
import com.kaveks.commonlib.dto.resume.ResumeResponse;
import com.kaveks.resumeservice.mapper.AwardMapper;
import com.kaveks.resumeservice.mapper.CertificationMapper;
import com.kaveks.resumeservice.mapper.EducationMapper;
import com.kaveks.resumeservice.mapper.LanguageMapper;
import com.kaveks.resumeservice.mapper.ProjectMapper;
import com.kaveks.resumeservice.mapper.ResumeMapper;
import com.kaveks.resumeservice.mapper.ResumeSkillMapper;
import com.kaveks.resumeservice.mapper.WorkExperienceMapper;
import com.kaveks.resumeservice.model.Resume;
import com.kaveks.resumeservice.payload.CreateResumeRequest;
import com.kaveks.resumeservice.repository.AwardRepository;
import com.kaveks.resumeservice.repository.CertificationRepository;
import com.kaveks.resumeservice.repository.EducationRepository;
import com.kaveks.resumeservice.repository.LanguageRepository;
import com.kaveks.resumeservice.repository.ProjectRepository;
import com.kaveks.resumeservice.repository.ResumeRepository;
import com.kaveks.resumeservice.repository.ResumeSkillRepository;
import com.kaveks.resumeservice.repository.WorkExperienceRepository;
import com.kaveks.resumeservice.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ResumeServiceImpl implements ResumeService {

    private final ResumeRepository resumeRepository;

    private final WorkExperienceRepository workExperienceRepository;
    private final EducationRepository educationRepository;
    private final ResumeSkillRepository resumeSkillRepository;
    private final ProjectRepository projectRepository;
    private final CertificationRepository certificationRepository;
    private final AwardRepository awardRepository;
    private final LanguageRepository languageRepository;

    private final ResumeMapper resumeMapper;
    private final WorkExperienceMapper workExperienceMapper;
    private final EducationMapper educationMapper;
    private final ResumeSkillMapper resumeSkillMapper;
    private final ProjectMapper projectMapper;
    private final CertificationMapper certificationMapper;
    private final AwardMapper awardMapper;
    private final LanguageMapper languageMapper;

    @Override
    public ResumeResponse createResume(
            CreateResumeRequest request,
            Long candidateId
    ) {
        Resume resume = Resume.builder()
                .title(request.getTitle())
                .candidateId(candidateId)
                .template(request.getTemplate() != null
                        ? request.getTemplate()
                        : ResumeTemplate.PROFESSIONAL)
                .visibility(request.getVisibility() != null
                        ? request.getVisibility()
                        : ResumeVisibility.PUBLIC)
                .isDefault(Boolean.TRUE.equals(request.getIsDefault()))
                .build();

        if (resume.isDefault()) {
            unsetCurrentDefault(candidateId);
        }

        Resume savedResume = resumeRepository.save(resume);

        return toCompleteResponse(savedResume);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeResponse getResumeById(
            Long resumeId,
            Long candidateId
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        return toCompleteResponse(resume);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResumeResponse> getMyResumes(Long candidateId) {
        return resumeRepository
                .findAllByCandidateIdAndActiveTrueOrderByUpdatedAtDesc(candidateId)
                .stream()
                .map(this::toCompleteResponse)
                .toList();
    }

    @Override
    public ResumeResponse updatePersonalInfo(
            Long resumeId,
            Long candidateId,
            PersonalInfoUpdate request
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        resume.setPersonalInfo(
                resumeMapper.updatePersonalInfo(
                        resume.getPersonalInfo(),
                        request
                )
        );

        Resume updatedResume = resumeRepository.save(resume);

        return toCompleteResponse(updatedResume);
    }

    @Override
    public ResumeResponse updateSummary(
            Long resumeId,
            Long candidateId,
            String summary
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        resume.setSummary(summary);

        Resume updatedResume = resumeRepository.save(resume);

        return toCompleteResponse(updatedResume);
    }

    @Override
    public ResumeResponse setDefault(
            Long resumeId,
            Long candidateId
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        unsetCurrentDefault(candidateId);

        resume.setDefault(true);

        Resume updatedResume = resumeRepository.save(resume);

        return toCompleteResponse(updatedResume);
    }

    @Override
    public void deleteResume(
            Long resumeId,
            Long candidateId
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        resume.setActive(false);

        resumeRepository.save(resume);
    }

    private ResumeResponse toCompleteResponse(Resume resume) {

        Long resumeId = resume.getId();

        return resumeMapper.toResponse(
                resume,

                workExperienceRepository
                        .findAllByResume_IdOrderByDisplayOrderAsc(resumeId)
                        .stream()
                        .map(workExperienceMapper::toResponse)
                        .toList(),

                educationRepository
                        .findAllByResume_IdOrderByDisplayOrderAsc(resumeId)
                        .stream()
                        .map(educationMapper::toResponse)
                        .toList(),

                resumeSkillRepository
                        .findAllByResume_IdOrderByDisplayOrderAsc(resumeId)
                        .stream()
                        .map(resumeSkillMapper::toResponse)
                        .toList(),

                projectRepository
                        .findAllByResume_IdOrderByDisplayOrderAsc(resumeId)
                        .stream()
                        .map(projectMapper::toResponse)
                        .toList(),

                certificationRepository
                        .findAllByResume_IdOrderByDisplayOrderAsc(resumeId)
                        .stream()
                        .map(certificationMapper::toResponse)
                        .toList(),

                awardRepository
                        .findAllByResume_IdOrderByDisplayOrderAsc(resumeId)
                        .stream()
                        .map(awardMapper::toResponse)
                        .toList(),

                languageRepository
                        .findAllByResume_IdOrderByDisplayOrderAsc(resumeId)
                        .stream()
                        .map(languageMapper::toResponse)
                        .toList()
        );
    }

    private Resume getOwnedResume(
            Long resumeId,
            Long candidateId
    ) {
        return resumeRepository
                .findByIdAndCandidateIdAndActiveTrue(resumeId, candidateId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Resume not found"
                ));
    }

    private void unsetCurrentDefault(Long candidateId) {
        resumeRepository.findByCandidateIdAndIsDefaultTrue(candidateId)
                .ifPresent(currentDefault -> {
                    currentDefault.setDefault(false);
                    resumeRepository.save(currentDefault);
                });
    }
}
