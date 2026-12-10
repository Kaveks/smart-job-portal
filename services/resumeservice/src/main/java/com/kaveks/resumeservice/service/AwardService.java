
package com.kaveks.resumeservice.service;

import com.kaveks.commonlib.dto.resume.AwardRequest;
import com.kaveks.commonlib.dto.resume.AwardResponse;
import com.kaveks.commonlib.dto.resume.AwardUpdateRequest;

import java.util.List;

public interface AwardService {

    AwardResponse addAward(
            Long resumeId,
            Long candidateId,
            AwardRequest request
    );

    List<AwardResponse> getResumeAwards(
            Long resumeId,
            Long candidateId
    );

    AwardResponse getAwardById(
            Long awardId,
            Long candidateId
    );

    AwardResponse updateAward(
            Long awardId,
            Long candidateId,
            AwardUpdateRequest request
    );

    void deleteAward(
            Long awardId,
            Long candidateId
    );
}
