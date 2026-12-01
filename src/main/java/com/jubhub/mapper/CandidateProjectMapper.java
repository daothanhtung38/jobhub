package com.jubhub.mapper;

import com.jubhub.model.dto.request.CandidateProjectRequest;
import com.jubhub.model.dto.response.CandidateProjectResponse;
import com.jubhub.model.entity.CandidateProject;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CandidateProjectMapper {

    @Mapping(source = "name", target = "projectName")
    @Mapping(source = "projectUrl", target = "demoUrl")
    @Mapping(target = "isCurrent", expression = "java(project.getEndDate() == null)")
    CandidateProjectResponse toResponse(CandidateProject project);

    List<CandidateProjectResponse> toListResponse(List<CandidateProject> projects);

    // Create request -> Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "candidate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(source = "projectName", target = "name")
    @Mapping(source = "demoUrl", target = "projectUrl")
    CandidateProject toEntity(CandidateProjectRequest request);

    // Update Request -> Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "candidate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(source = "projectName", target = "name")
    @Mapping(source = "demoUrl", target = "projectUrl")
    void updateEntityFromRequest(
            CandidateProjectRequest request,
            @MappingTarget CandidateProject project
    );
}

