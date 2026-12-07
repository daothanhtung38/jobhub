package com.jubhub.service.interfaces;

import com.jubhub.model.dto.request.CandidateEmploymentStatusRequest;
import com.jubhub.model.dto.request.CandidateProjectRequest;
import com.jubhub.model.dto.response.CandidateEmploymentStatusResponse;
import com.jubhub.model.dto.response.CandidateProjectResponse;
import com.jubhub.model.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

public interface CandidateProjectService {
    CandidateProjectResponse createCandidateProject(User currentUser, CandidateProjectRequest request);

    List<CandidateProjectResponse> getAllCandidateProject(User currentUser);

    CandidateProjectResponse getCandidateProjectById(User currentUser, UUID id);

    CandidateProjectResponse updateCandidateProject(User currentUser, CandidateProjectRequest request, UUID id);

    void deleteCandidateProject(User currentUser, UUID id);

}
