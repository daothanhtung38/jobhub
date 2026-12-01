package com.jubhub.mapper;

import com.jubhub.model.dto.request.CandidateCertificationRequest;
import com.jubhub.model.dto.response.CandidateCertificationResponse;
import com.jubhub.model.entity.CandidateCertification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CandidateCertificationMapper {
    // Entity -> Response
    CandidateCertificationResponse toResponse(
            CandidateCertification certification
    );

    // List Entity -> List Response
    List<CandidateCertificationResponse> toResponseList(
            List<CandidateCertification> certifications
    );

    // Create Request -> Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "candidate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CandidateCertification toEntity(
            CandidateCertificationRequest request
    );

    // Update Request -> Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "candidate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(
            CandidateCertificationRequest request,
            @MappingTarget CandidateCertification certification
    );
}
