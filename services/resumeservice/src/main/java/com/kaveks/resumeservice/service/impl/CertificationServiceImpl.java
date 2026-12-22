package com.kaveks.resumeservice.service.impl;

import com.kaveks.commonlib.dto.resume.CertificationRequest;
import com.kaveks.commonlib.dto.resume.CertificationResponse;
import com.kaveks.commonlib.dto.resume.CertificationUpdateRequest;
import com.kaveks.resumeservice.mapper.CertificationMapper;
import com.kaveks.resumeservice.model.Certification;
import com.kaveks.resumeservice.model.Resume;
import com.kaveks.resumeservice.repository.CertificationRepository;
import com.kaveks.resumeservice.repository.ResumeRepository;
import com.kaveks.resumeservice.service.CertificationService;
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
public class CertificationServiceImpl implements CertificationService {

    private final CertificationRepository certificationRepository;
    private final ResumeRepository resumeRepository;
    private final CertificationMapper certificationMapper;
    @Override
    @Transactional
    public List<CertificationResponse> addCertification(
            Long resumeId,
            Long candidateId,
            List<CertificationRequest> requests
    ) {
        Resume resume = getOwnedResume(resumeId, candidateId);

        requests.forEach(request ->
                validateDates(
                        request.getIssueDate(),
                        request.getExpirationDate(),
                        Boolean.TRUE.equals(request.getDoesNotExpire())
                )
        );

        List<Certification> certifications = requests.stream()
                .map(request -> certificationMapper.toEntity(request, resume))
                .toList();

        List<Certification> savedCertifications =
                certificationRepository.saveAll(certifications);

        return savedCertifications.stream()
                .map(certificationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificationResponse> getResumeCertifications(
            Long resumeId,
            Long candidateId
    ) {
        getOwnedResume(resumeId, candidateId);

        return certificationRepository
                .findAllByResume_IdOrderByDisplayOrderAsc(resumeId)
                .stream()
                .map(certificationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CertificationResponse getCertificationById(
            Long certificationId,
            Long candidateId
    ) {
        Certification certification = getOwnedCertification(
                certificationId,
                candidateId
        );

        return certificationMapper.toResponse(certification);
    }

    @Override
    public CertificationResponse updateCertification(
            Long certificationId,
            Long candidateId,
            CertificationUpdateRequest request
    ) {
        Certification certification = getOwnedCertification(
                certificationId,
                candidateId
        );

        certificationMapper.updateCertification(certification, request);
        validateDates(
                certification.getIssueDate(),
                certification.getExpirationDate(),
                Boolean.TRUE.equals(certification.getDoesNotExpire())
        );

        Certification updatedCertification =
                certificationRepository.save(certification);

        return certificationMapper.toResponse(updatedCertification);
    }

    @Override
    public void deleteCertification(
            Long certificationId,
            Long candidateId
    ) {
        Certification certification = getOwnedCertification(
                certificationId,
                candidateId
        );

        certificationRepository.delete(certification);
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

    private Certification getOwnedCertification(
            Long certificationId,
            Long candidateId
    ) {
        Certification certification = certificationRepository
                .findById(certificationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Certification not found"
                ));

        getOwnedResume(
                certification.getResume().getId(),
                candidateId
        );

        return certification;
    }
    private void validateDates(
            LocalDate issueDate,
            LocalDate expirationDate,
            boolean doesNotExpire
    ) {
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

        if (expirationDate != null && expirationDate.isBefore(issueDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Expiration date cannot be before issue date"
            );
        }

        if (doesNotExpire && expirationDate != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Expiration date must be null when certification does not expire"
            );
        }
    }
}