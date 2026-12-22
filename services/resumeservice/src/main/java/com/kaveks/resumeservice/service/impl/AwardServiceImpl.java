
package com.kaveks.resumeservice.service.impl;

import com.kaveks.commonlib.dto.resume.AwardRequest;
import com.kaveks.commonlib.dto.resume.AwardResponse;
import com.kaveks.commonlib.dto.resume.AwardUpdateRequest;
import com.kaveks.resumeservice.mapper.AwardMapper;
import com.kaveks.resumeservice.model.Award;
import com.kaveks.resumeservice.model.Resume;
import com.kaveks.resumeservice.repository.AwardRepository;
import com.kaveks.resumeservice.repository.ResumeRepository;
import com.kaveks.resumeservice.service.AwardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AwardServiceImpl implements AwardService {

    private final AwardRepository awardRepository;
    private final ResumeRepository resumeRepository;
    private final AwardMapper awardMapper;

    @Override
    @Transactional
    public List<AwardResponse> addAward(
            Long resumeId,
            Long candidateId,
            List<AwardRequest> requests
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        requests.forEach(request ->
                validateIssueDate(request.getIssueDate())
        );

        List<Award> awards = requests.stream()
                .map(request -> awardMapper.toEntity(request, resume))
                .toList();

        List<Award> savedAwards = awardRepository.saveAll(awards);

        return savedAwards.stream()
                .map(awardMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AwardResponse> getResumeAwards(
            Long resumeId,
            Long candidateId
    ) {
        getOwnedResume(resumeId, candidateId);

        return awardRepository
                .findAllByResume_IdOrderByDisplayOrderAsc(resumeId)
                .stream()
                .map(awardMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AwardResponse getAwardById(
            Long awardId,
            Long candidateId
    ) {
        Award award = getOwnedAward(awardId, candidateId);

        return awardMapper.toResponse(award);
    }

    @Override
    public AwardResponse updateAward(
            Long awardId,
            Long candidateId,
            AwardUpdateRequest request
    ) {
        Award award = getOwnedAward(awardId, candidateId);

        awardMapper.updateAward(award, request);

        validateIssueDate(award.getIssueDate());

        Award updatedAward = awardRepository.save(award);

        return awardMapper.toResponse(updatedAward);
    }

    @Override
    public void deleteAward(
            Long awardId,
            Long candidateId
    ) {
        Award award = getOwnedAward(awardId, candidateId);

        awardRepository.delete(award);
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

    private Award getOwnedAward(
            Long awardId,
            Long candidateId
    ) {
        Award award = awardRepository
                .findById(awardId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Award not found"
                ));

        getOwnedResume(
                award.getResume().getId(),
                candidateId
        );

        return award;
    }

    private void validateIssueDate(LocalDate issueDate) {
        if (issueDate == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Issue date is required"
            );
        }

        if (issueDate.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Issue date cannot be in the future"
            );
        }
    }
}
