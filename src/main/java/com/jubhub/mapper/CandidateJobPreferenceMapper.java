package com.jubhub.mapper;

import com.jubhub.model.dto.request.CandidateJobPreferenceRequest;
import com.jubhub.model.dto.request.CandidateSalaryPreferenceRequest;
import com.jubhub.model.dto.response.CandidateJobPreferenceResponse;
import com.jubhub.model.entity.CandidateJobPreference;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CandidateJobPreferenceMapper {
    // Entity -> Response
    CandidateJobPreferenceResponse toResponse(
            CandidateJobPreference preference
    );

    // Cập nhật vị trí mong muốn
    @BeanMapping(ignoreByDefault = true)
    @Mapping(
            source = "preferredJobTitle",
            target = "preferredJobTitle",
            qualifiedByName = "normalizeJobTitle"
    )
    void updateJobTitle(
            CandidateJobPreferenceRequest request,
            @MappingTarget CandidateJobPreference preference
    );

    // Chuẩn hóa tên vị trí
    @Named("normalizeJobTitle")
    default String normalizeJobTitle(String jobTitle) {
        return jobTitle == null ? null : jobTitle.trim();
    }

    @BeanMapping(ignoreByDefault = true)
    @Mapping(
            source = "expectedSalaryMin",
            target = "expectedSalaryMin"
    )
    @Mapping(
            source = "expectedSalaryMax",
            target = "expectedSalaryMax"
    )
    @Mapping(
            source = "salaryNegotiable",
            target = "salaryNegotiable"
    )
    void updateSalary(
            CandidateSalaryPreferenceRequest request,
            @MappingTarget CandidateJobPreference preference
    );
}
