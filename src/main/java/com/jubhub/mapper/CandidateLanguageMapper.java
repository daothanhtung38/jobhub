package com.jubhub.mapper;

import com.jubhub.model.dto.response.CandidateLanguageResponse;
import com.jubhub.model.entity.CandidateLanguage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CandidateLanguageMapper {

    @Mapping(target = "languageId", source = "language.id")
    @Mapping(target = "name", source = "language.name")
    @Mapping(target = "code", source = "language.code")
    @Mapping(target = "proficiencyLevelName", source = "proficiencyLevel.displayName")
    CandidateLanguageResponse toResponse(CandidateLanguage candidateLanguage);

    List<CandidateLanguageResponse> toResponseList(List<CandidateLanguage> candidateLanguages);
}
