package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.mapper.CandidateSkillMapper;
import com.jubhub.model.dto.request.CandidateCvCreateRequest;
import com.jubhub.model.dto.request.CandidateCvSkillsUpdateRequest;
import com.jubhub.model.dto.response.CandidateCvResponse;
import com.jubhub.model.entity.CandidateCv;
import com.jubhub.model.entity.CandidateProfile;
import com.jubhub.model.entity.CandidateSkill;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.CvType;
import com.jubhub.respository.CandidateCvRepository;
import com.jubhub.respository.CandidateProfileRepository;
import com.jubhub.respository.CandidateSkillRepository;
import com.jubhub.service.interfaces.CandidateCvService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CandidateCvServiceImpl implements CandidateCvService {
    private final CandidateCvRepository candidateCvRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final CandidateSkillRepository candidateSkillRepository;
    private final CandidateSkillMapper candidateSkillMapper;
    private final JsonMapper jsonMapper;

    @Override
    @Transactional
    public CandidateCvResponse createOnlineCv(User currentUser, CandidateCvCreateRequest request) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new DuplicateResourceException("Không tìm thấy hồ sơ ứng viên", HttpStatus.NOT_FOUND));

        ObjectNode content = jsonMapper.createObjectNode();
        setCvSkills(content, profile.getId(), request.skillIds());
        CandidateCv cv = CandidateCv.builder()
                .candidate(profile)
                .title(request.title().strip())
                .cvType(CvType.ONLINE)
                .contentJson(jsonMapper.writeValueAsString(content))
                .build();

        return toResponse(candidateCvRepository.saveAndFlush(cv), content);
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateCvResponse getOnlineCv(User currentUser, UUID cvId) {
        CandidateCv cv = candidateCvRepository.findByIdAndCandidate_User_IdAndCvType(cvId, currentUser.getId(), CvType.ONLINE)
                .orElseThrow(this::cvNotFound);
        return toResponse(cv, readContent(cv));
    }

    @Override
    @Transactional
    public CandidateCvResponse updateCvSkills(User currentUser, UUID cvId, CandidateCvSkillsUpdateRequest request) {
        CandidateCv cv = candidateCvRepository
                .findForUpdateByIdAndCandidate_User_IdAndCvType(cvId, currentUser.getId(), CvType.ONLINE)
                .orElseThrow(this::cvNotFound);
        if (!(readContent(cv) instanceof ObjectNode content)) {
            throw new DuplicateResourceException("Nội dung CV không hỗ trợ cập nhật kỹ năng", HttpStatus.CONFLICT);
        }

        setCvSkills(content, cv.getCandidate().getId(), request.skillIds());
        cv.setContentJson(jsonMapper.writeValueAsString(content));
        return toResponse(candidateCvRepository.saveAndFlush(cv), content);
    }

    private void setCvSkills(ObjectNode content, UUID candidateId, Set<UUID> skillIds) {
        List<CandidateSkill> skills = candidateSkillRepository.findByCandidate_IdOrderBySkill_NameAsc(candidateId);
        if (skillIds != null) {
            skills = skills.stream()
                    .filter(skill -> skillIds.contains(skill.getId().getSkillId()))
                    .toList();
            if (skills.size() != skillIds.size()) {
                throw new IllegalArgumentException("Chỉ có thể chọn kỹ năng đã có trong hồ sơ của bạn");
            }
        }
        content.set("skills", jsonMapper.valueToTree(candidateSkillMapper.toResponseList(skills)));
    }

    private JsonNode readContent(CandidateCv cv) {
        JsonNode content = cv.getContentJson() == null ? null : jsonMapper.readTree(cv.getContentJson());
        return content == null || content.isNull() ? jsonMapper.createObjectNode() : content;
    }

    private CandidateCvResponse toResponse(CandidateCv cv, JsonNode content) {
        return new CandidateCvResponse(cv.getId(), cv.getTitle(), cv.getCvType(), content, cv.getCreatedAt(), cv.getUpdatedAt());
    }

    private DuplicateResourceException cvNotFound() {
        return new DuplicateResourceException("Không tìm thấy CV online", HttpStatus.NOT_FOUND);
    }
}
