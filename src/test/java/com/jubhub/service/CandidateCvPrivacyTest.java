package com.jubhub.service;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.model.entity.CandidateCv;
import com.jubhub.model.entity.CandidateProfile;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.CvType;
import com.jubhub.model.enums.ProfileVisibility;
import com.jubhub.model.enums.UserStatus;
import com.jubhub.respository.CandidateCvRepository;
import com.jubhub.respository.CandidateProfileRepository;
import com.jubhub.respository.UserRepository;
import com.jubhub.service.interfaces.CandidateCvService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class CandidateCvPrivacyTest {
    @Autowired
    private CandidateCvService candidateCvService;
    @Autowired
    private CandidateCvRepository candidateCvRepository;
    @Autowired
    private CandidateProfileRepository candidateProfileRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    void recruitmentVisibilityRequiresBothTheCvAndItsProfileToOptIn() {
        User owner = createUser();
        CandidateProfile profile = candidateProfileRepository.save(CandidateProfile.builder().user(owner).build());
        CandidateCv cv = candidateCvRepository.saveAndFlush(CandidateCv.builder()
                .candidate(profile)
                .title("Backend Developer")
                .cvType(CvType.ONLINE)
                .contentJson("{\"skills\":[]}")
                .build());
        UUID cvId = cv.getId();

        assertThat(candidateCvService.getPrivacy(owner, cvId).isSearchable()).isFalse();
        assertHiddenFromRecruiters(cvId);

        candidateCvService.updatePrivacy(owner, cvId, true);
        assertHiddenFromRecruiters(cvId);

        profile.setProfileVisibility(ProfileVisibility.RECRUITERS_ONLY);
        candidateProfileRepository.saveAndFlush(profile);
        assertHiddenFromRecruiters(cvId);

        profile.setIsSearchable(true);
        candidateProfileRepository.saveAndFlush(profile);
        assertThat(candidateCvService.getRecruiterVisibleOnlineCv(cvId).id()).isEqualTo(cvId);

        User otherCandidate = createUser();
        assertThatThrownBy(() -> candidateCvService.getPrivacy(otherCandidate, cvId))
                .isInstanceOfSatisfying(DuplicateResourceException.class,
                        ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.NOT_FOUND));

        candidateCvService.updatePrivacy(owner, cvId, false);
        assertHiddenFromRecruiters(cvId);
        assertThat(candidateCvService.getOnlineCv(owner, cvId).id()).isEqualTo(cvId);
    }

    private User createUser() {
        return userRepository.save(User.builder()
                .email(UUID.randomUUID() + "@example.test")
                .fullName("CV privacy test")
                .passwordHash("unused-in-test")
                .status(UserStatus.ACTIVE)
                .build());
    }

    private void assertHiddenFromRecruiters(UUID cvId) {
        assertThatThrownBy(() -> candidateCvService.getRecruiterVisibleOnlineCv(cvId))
                .isInstanceOfSatisfying(DuplicateResourceException.class,
                        ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.NOT_FOUND));
    }
}
