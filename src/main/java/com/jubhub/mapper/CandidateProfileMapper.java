package com.jubhub.mapper;

import com.jubhub.model.dto.request.CandidateEmploymentStatusRequest;
import com.jubhub.model.dto.request.CandidateProfileVisibilityRequest;
import com.jubhub.model.dto.request.CandidateSearchabilityRequest;
import com.jubhub.model.dto.request.UpdateCandidateProfileRequest;
import com.jubhub.model.dto.response.*;
import com.jubhub.model.entity.CandidateProfile;
import com.jubhub.model.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CandidateProfileMapper {

    @Mapping(target = "profileId", source = "profile.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "fullName", source = "user.fullName")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "avatarUrl", source = "user.avatarUrl")
    @Mapping(target = "createdAt", source = "profile.createdAt")
    @Mapping(target = "updatedAt", source = "profile.updatedAt")
    CandidateProfileResponse toResponse(CandidateProfile profile, User user);

    default CandidateProfileResponse toResponse(CandidateProfile profile) {
        if (profile == null) {
            return null;
        }
        return toResponse(profile, profile.getUser());
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "educations", ignore = true)
    @Mapping(target = "experiences", ignore = true)
    @Mapping(target = "projects", ignore = true)
    @Mapping(target = "certifications", ignore = true)
    @Mapping(target = "skills", ignore = true)
    @Mapping(target = "hiddenCompanies", ignore = true)
    @Mapping(target = "cvs", ignore = true)
    @Mapping(target = "languages", ignore = true)
    @Mapping(target = "jobPreference", ignore = true)
    void updateEntityFromRequest(UpdateCandidateProfileRequest request, @MappingTarget CandidateProfile profile);


    // Entity -> Response
    @Mapping(
            source = "employmentStatus.displayName",
            target = "employmentStatusName"
    )
    CandidateEmploymentStatusResponse toEmploymentStatusResponse(
            CandidateProfile profile
    );

    // Cập nhật trạng thái tìm việc
    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "employmentStatus", target = "employmentStatus")
    void updateEmploymentStatus(
            CandidateEmploymentStatusRequest request,
            @MappingTarget CandidateProfile profile
    );

    // Entity -> Response
    CandidateSearchabilityResponse toSearchabilityResponse(
            CandidateProfile profile
    );

    // Request -> Entity
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "isSearchable")
    void updateSearchability(
            CandidateSearchabilityRequest request,
            @MappingTarget CandidateProfile profile
    );

    // Entity -> Response
    @Mapping(
            source = "profileVisibility.displayName",
            target = "profileVisibilityName"
    )
    CandidateProfileVisibilityResponse toVisibilityResponse(
            CandidateProfile profile
    );

    // Request -> Entity
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "profileVisibility")
    void updateVisibility(
            CandidateProfileVisibilityRequest request,
            @MappingTarget CandidateProfile profile
    );

    // Map thông tin cá nhân
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.fullName", target = "fullName")
    @Mapping(source = "user.email", target = "email")
    @Mapping(source = "user.phone", target = "phone")
    @Mapping(source = "user.avatarUrl", target = "avatarUrl")
    CandidatePersonalInfoResponse toPersonalInfoResponse(
            CandidateProfile profile
    );

    // Map quyền rieeng tư
    @Mapping(
            source = "employmentStatus.displayName",
            target = "employmentStatusName"
    )
    @Mapping(
            source = "profileVisibility.displayName",
            target = "profileVisibilityName"
    )
    CandidatePrivacySettingsResponse toPrivacySettingsResponse(
            CandidateProfile profile
    );
}
