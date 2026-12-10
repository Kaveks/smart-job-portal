package com.kaveks.resumeservice.service;

import com.kaveks.commonlib.dto.resume.CertificationRequest;
import com.kaveks.commonlib.dto.resume.CertificationResponse;
import com.kaveks.commonlib.dto.resume.CertificationUpdateRequest;

import java.util.List;

public interface CertificationService {

    CertificationResponse addCertification(
            Long resumeId,
            Long candidateId,
            CertificationRequest request
    );

    List<CertificationResponse> getResumeCertifications(
            Long resumeId,
            Long candidateId
    );

    CertificationResponse getCertificationById(
            Long certificationId,
            Long candidateId
    );

    CertificationResponse updateCertification(
            Long certificationId,
            Long candidateId,
            CertificationUpdateRequest request
    );

    void deleteCertification(
            Long certificationId,
            Long candidateId
    );
}