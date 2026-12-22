package com.kaveks.resumeservice.service.impl;

import com.kaveks.commonlib.dto.resume.ResumeSkillRequest;
import com.kaveks.commonlib.dto.resume.ResumeSkillResponse;
import com.kaveks.resumeservice.mapper.ResumeSkillMapper;
import com.kaveks.resumeservice.model.Resume;
import com.kaveks.resumeservice.model.ResumeSkill;

import com.kaveks.resumeservice.payload.ResumeSkillUpdateRequest;
import com.kaveks.resumeservice.repository.ResumeRepository;
import com.kaveks.resumeservice.repository.ResumeSkillRepository;
import com.kaveks.resumeservice.service.ResumeSkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ResumeSkillServiceImpl implements ResumeSkillService {

    private final ResumeSkillRepository resumeSkillRepository;
    private final ResumeRepository resumeRepository;
    private final ResumeSkillMapper resumeSkillMapper;

    @Override
    @Transactional
    public List<ResumeSkillResponse> addSkills(
            Long resumeId,
            Long candidateId,
            List<ResumeSkillRequest> requests
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        List<ResumeSkill> skills = requests.stream()
                .map(request -> resumeSkillMapper.toEntity(request, resume))
                .toList();

        List<ResumeSkill> savedSkills = resumeSkillRepository.saveAll(skills);

        return savedSkills.stream()
                .map(resumeSkillMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResumeSkillResponse> getResumeSkills(
            Long resumeId,
            Long candidateId
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        return resumeSkillRepository
                .findAllByResume_IdOrderByDisplayOrderAsc(resume.getId())
                .stream()
                .map(resumeSkillMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeSkillResponse getSkillById(
            Long skillId,
            Long candidateId
    ) {
        ResumeSkill skill = getOwnedSkill(skillId, candidateId);

        return resumeSkillMapper.toResponse(skill);
    }

    @Override
    public ResumeSkillResponse updateSkill(
            Long skillId,
            Long candidateId,
            ResumeSkillUpdateRequest request
    ) {
        ResumeSkill skill = getOwnedSkill(skillId, candidateId);

        if (request.getName() != null && request.getName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Skill name cannot be blank"
            );
        }

        resumeSkillMapper.updateSkill(skill, request);

        ResumeSkill updatedSkill = resumeSkillRepository.save(skill);

        return resumeSkillMapper.toResponse(updatedSkill);
    }

    @Override
    public void deleteSkill(
            Long skillId,
            Long candidateId
    ) {
        ResumeSkill skill = getOwnedSkill(skillId, candidateId);

        resumeSkillRepository.delete(skill);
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

    private ResumeSkill getOwnedSkill(
            Long skillId,
            Long candidateId
    ) {
        ResumeSkill skill = resumeSkillRepository.findById(skillId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Resume skill not found"
                ));

        // Verify that the skill belongs to an active resume
        // owned by the authenticated candidate.
        getOwnedResume(skill.getResume().getId(), candidateId);

        return skill;
    }
}