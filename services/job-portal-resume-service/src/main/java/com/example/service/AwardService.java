package com.example.service;

import com.example.dto.response.AwardResponse;
import com.example.payload.AddAwardRequest;

import java.util.List;

public interface AwardService {

    AwardResponse addAward(Long resumeId, Long candidateId, AddAwardRequest req) throws Exception;
    List<AwardResponse> getAwards(Long resumeId);
    AwardResponse updateAward(Long awardId, Long resumeId, Long candidateId, AddAwardRequest req) throws Exception;
    void deleteAward(Long awardId, Long resumeId, Long candidateId) throws Exception;

}
