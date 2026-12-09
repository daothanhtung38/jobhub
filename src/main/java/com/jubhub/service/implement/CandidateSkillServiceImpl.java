package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.mapper.CandidateSkillMapper;
import com.jubhub.model.dto.request.CandidateSkillCreateRequest;
import com.jubhub.model.dto.request.CandidateSkillUpdateRequest;
import com.jubhub.model.dto.response.CandidateSkillResponse;
import com.jubhub.model.entity.*;
import com.jubhub.model.enums.ProficiencyLevel;
import com.jubhub.respository.CandidateProfileRepository;
import com.jubhub.respository.CandidateSkillRepository;
import com.jubhub.respository.SkillRepository;
import com.jubhub.respository.UserRepository;
import com.jubhub.service.interfaces.CandidateSkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CandidateSkillServiceImpl implements CandidateSkillService {
    private final CandidateProfileRepository candidateProfileRepository;
    private final CandidateSkillRepository candidateSkillRepository;
    private final CandidateSkillMapper candidateSkillMapper;
    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    // Lấy danh sách các skill
    @Override
    @Transactional
    public List<CandidateSkillResponse> getSkill(User currentUser) {
        CandidateProfile profile = candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> getProfileForUpdate(currentUser));
        List<CandidateSkill> skills = candidateSkillRepository.findByCandidateId(profile.getId());
        return candidateSkillMapper.toResponseList(skills);
    }

    // Thêm mới skill
    @Override
    @Transactional
    public CandidateSkillResponse createCandidateSkill(User currentUser, CandidateSkillCreateRequest request) {
        CandidateProfile profile = getProfileForUpdate(currentUser);
        Skill skill = getCatalogSkill(request.getSkillId());

        // tạo candidateSkillId
        CandidateSkillId skillId = new CandidateSkillId(profile.getId(), skill.getId());

        // Kiểm tra xem ứng viên đã thêm kỹ năng này trước đó chưa (tránh trùng)
        if (candidateSkillRepository.existsById(skillId)) {
            throw new DuplicateResourceException("Skill " + skill.getName() + " đã tồn tại trong kĩ năng của bạn", HttpStatus.CONFLICT);
        }

        // Tạo bản ghi mới
        CandidateSkill candidateSkill = newCandidateSkill(profile, skillId, skill);
        applySkillDetails(candidateSkill, request.getProficiencyLevel(), request.getYearsOfExperience());

        return candidateSkillMapper.toResponse(candidateSkillRepository.save(candidateSkill));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void saveProfileSkills(CandidateProfile profile, List<CandidateSkillCreateRequest> skills) {
        Set<UUID> skillIds = new HashSet<>();
        for (CandidateSkillCreateRequest request : skills) {
            if (!skillIds.add(request.getSkillId())) {
                throw new IllegalArgumentException("Kỹ năng bị lặp trong hồ sơ: " + request.getSkillId());
            }

            CandidateSkillId id = new CandidateSkillId(profile.getId(), request.getSkillId());
            CandidateSkill candidateSkill = candidateSkillRepository.findById(id)
                    .orElseGet(() -> newCandidateSkill(profile, id, getCatalogSkill(request.getSkillId())));
            applySkillDetails(candidateSkill, request.getProficiencyLevel(), request.getYearsOfExperience());
            candidateSkillRepository.save(candidateSkill);
        }
    }

    // Cập nhật skill
    @Override
    @Transactional
    public CandidateSkillResponse updateCandidateSkill(User currentUser, UUID skillId, CandidateSkillUpdateRequest request) {
        CandidateProfile profile = getProfileForUpdate(currentUser);

        CandidateSkillId candidateSkillId = CandidateSkillId.builder()
                .candidateId(profile.getId())
                .skillId(skillId)
                .build();

        CandidateSkill candidateSkill = candidateSkillRepository.findById(candidateSkillId)
                .orElseThrow(() -> new DuplicateResourceException("Kỹ năng này chưa có trong cv của bạn", HttpStatus.NOT_FOUND));

        applySkillDetails(candidateSkill, request.getProficiencyLevel(), request.getYearsOfExperience());

        CandidateSkill update = candidateSkillRepository.save(candidateSkill);

        return candidateSkillMapper.toResponse(update);
    }

    @Override
    @Transactional
    public void deleteCandidateSkill(User currentUser, UUID skillId) {
        CandidateProfile profile = getProfileForUpdate(currentUser);

        CandidateSkillId candidateSkillId = CandidateSkillId.builder()
                .candidateId(profile.getId())
                .skillId(skillId)
                .build();

        if (!candidateSkillRepository.existsById(candidateSkillId)) {
            throw new DuplicateResourceException("Kỹ năng này không tồn tại trong hồ sơ của bạn", HttpStatus.NOT_FOUND);
        }
        candidateSkillRepository.deleteById(candidateSkillId);
    }

    private CandidateProfile getProfileForUpdate(User currentUser) {
        User user = userRepository.findForUpdateById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông tin tài khoản người dùng"));
        return candidateProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> candidateProfileRepository.save(CandidateProfile.builder().user(user).build()));
    }

    private Skill getCatalogSkill(UUID skillId) {
        return skillRepository.findById(skillId)
                .orElseThrow(() -> new DuplicateResourceException(
                        "Không tìm thấy kỹ năng với ID " + skillId, HttpStatus.NOT_FOUND
                ));
    }

    private CandidateSkill newCandidateSkill(CandidateProfile profile, CandidateSkillId id, Skill skill) {
        return CandidateSkill.builder().id(id).candidate(profile).skill(skill).build();
    }

    private void applySkillDetails(CandidateSkill skill, ProficiencyLevel level, BigDecimal yearsOfExperience) {
        skill.setProficiencyLevel(level);
        if (yearsOfExperience != null) {
            skill.setYearsOfExperience(yearsOfExperience);
        }
    }
}
