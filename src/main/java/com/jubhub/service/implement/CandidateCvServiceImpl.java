package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.mapper.CandidateSkillMapper;
import com.jubhub.model.dto.request.CandidateCvCreateRequest;
import com.jubhub.model.dto.request.CandidateCvSkillsUpdateRequest;
import com.jubhub.model.dto.response.CandidateCvDownload;
import com.jubhub.model.dto.response.CandidateCvPrivacyResponse;
import com.jubhub.model.dto.response.CandidateCvResponse;
import com.jubhub.model.dto.response.CandidateCvSummaryResponse;
import com.jubhub.model.dto.response.RecruiterCvSummaryResponse;
import com.jubhub.model.entity.CandidateCv;
import com.jubhub.model.entity.CandidateProfile;
import com.jubhub.model.entity.CandidateSkill;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.CvType;
import com.jubhub.respository.CandidateCvRepository;
import com.jubhub.respository.CandidateProfileRepository;
import com.jubhub.respository.CandidateSkillRepository;
import com.jubhub.service.interfaces.CandidateCvService;
import com.jubhub.storage.CandidateCvFileStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CandidateCvServiceImpl implements CandidateCvService {
    private final CandidateCvRepository candidateCvRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final CandidateSkillRepository candidateSkillRepository;
    private final CandidateSkillMapper candidateSkillMapper;
    private final JsonMapper jsonMapper;
    private final CandidateCvPdfValidator pdfValidator;
    private final CandidateCvFileStorage fileStorage;

    @Override
    @Transactional
    public CandidateCvResponse createOnlineCv(User currentUser, CandidateCvCreateRequest request) {
        String targetPosition = normalizeTargetPosition(request.targetPosition());
        CandidateProfile profile = getProfile(currentUser);

        ObjectNode content = jsonMapper.createObjectNode();
        setCvSkills(content, profile.getId(), request.skillIds());
        CandidateCv cv = CandidateCv.builder()
                .candidate(profile)
                .title(request.title().strip())
                .targetPosition(targetPosition)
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

    @Override
    @Transactional
    public CandidateCvSummaryResponse uploadPdf(User currentUser, MultipartFile file, String title, String targetPosition) {
        String position = normalizeTargetPosition(targetPosition);
        CandidateProfile profile = getProfile(currentUser);
        CandidateCvPdfValidator.PdfUpload upload = pdfValidator.validate(file);
        String cvTitle = resolveTitle(title, upload.fileName());
        String fileKey = UUID.randomUUID() + ".pdf";

        try {
            fileStorage.store(fileKey, upload.bytes());
        } catch (IOException ex) {
            log.error("Không thể lưu tệp CV {}", fileKey, ex);
            throw new DuplicateResourceException("Kho lưu trữ CV chưa sẵn sàng", HttpStatus.SERVICE_UNAVAILABLE);
        }
        registerUploadCleanup(fileKey);

        CandidateCv cv = CandidateCv.builder()
                .candidate(profile)
                .title(cvTitle)
                .targetPosition(position)
                .cvType(CvType.UPLOADED)
                .fileKey(fileKey)
                .originalFileName(upload.fileName())
                .mimeType(MediaType.APPLICATION_PDF_VALUE)
                .fileSize((long) upload.bytes().length)
                .build();
        return toSummary(candidateCvRepository.saveAndFlush(cv));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CandidateCvSummaryResponse> getCandidateCvs(User currentUser, String targetPosition) {
        String position = normalizeTargetPosition(targetPosition);
        UUID userId = currentUser.getId();
        List<CandidateCv> cvs = position == null
                ? candidateCvRepository.findByCandidate_User_IdOrderByCreatedAtDescIdDesc(userId)
                : candidateCvRepository.findByCandidate_User_IdAndTargetPositionIgnoreCaseOrderByCreatedAtDescIdDesc(
                        userId, position);
        return cvs.stream().map(this::toSummary).toList();
    }

    @Override
    @Transactional
    public CandidateCvSummaryResponse updateTargetPosition(User currentUser, UUID cvId, String targetPosition) {
        String position = normalizeTargetPosition(targetPosition);
        CandidateCv cv = getOwnedCvForUpdate(currentUser, cvId);
        cv.setTargetPosition(position);
        return toSummary(candidateCvRepository.saveAndFlush(cv));
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateCvPrivacyResponse getPrivacy(User currentUser, UUID cvId) {
        CandidateCv cv = candidateCvRepository.findByIdAndCandidate_User_Id(cvId, currentUser.getId())
                .orElseThrow(this::candidateCvNotFound);
        return toPrivacyResponse(cv);
    }

    @Override
    @Transactional
    public CandidateCvPrivacyResponse updatePrivacy(User currentUser, UUID cvId, boolean searchable) {
        CandidateCv cv = getOwnedCvForUpdate(currentUser, cvId);
        cv.setIsSearchable(searchable);
        return toPrivacyResponse(candidateCvRepository.saveAndFlush(cv));
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateCvDownload downloadPdf(User currentUser, UUID cvId) {
        CandidateCv cv = candidateCvRepository
                .findByIdAndCandidate_User_IdAndCvType(cvId, currentUser.getId(), CvType.UPLOADED)
                .orElseThrow(() -> new DuplicateResourceException("Không tìm thấy CV PDF", HttpStatus.NOT_FOUND));
        return loadPdf(cv);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RecruiterCvSummaryResponse> getRecruiterVisibleCvs(int page, int size) {
        PageRequest paging = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 50),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        return candidateCvRepository.findRecruiterVisibleCvs(paging)
                .map(cv -> new RecruiterCvSummaryResponse(cv.getId(), cv.getTitle(), cv.getTargetPosition(), cv.getCvType()));
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateCvResponse getRecruiterVisibleOnlineCv(UUID cvId) {
        CandidateCv cv = candidateCvRepository.findRecruiterVisibleCv(cvId, CvType.ONLINE)
                .orElseThrow(this::candidateCvNotFound);
        return toResponse(cv, readContent(cv));
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateCvDownload downloadRecruiterVisiblePdf(UUID cvId) {
        CandidateCv cv = candidateCvRepository.findRecruiterVisibleCv(cvId, CvType.UPLOADED)
                .orElseThrow(this::candidateCvNotFound);
        return loadPdf(cv);
    }

    private CandidateCvDownload loadPdf(CandidateCv cv) {
        try {
            Resource pdf = fileStorage.load(cv.getFileKey());
            String fileName = StringUtils.hasText(cv.getOriginalFileName())
                    ? cv.getOriginalFileName() : "CV-" + cv.getId() + ".pdf";
            return new CandidateCvDownload(fileName, pdf.contentLength(), pdf);
        } catch (NoSuchFileException ex) {
            throw new DuplicateResourceException("Không tìm thấy tệp CV PDF", HttpStatus.NOT_FOUND);
        } catch (IOException ex) {
            log.error("Không thể đọc tệp của CV {}", cv.getId(), ex);
            throw new DuplicateResourceException("Kho lưu trữ CV chưa sẵn sàng", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private CandidateCv getOwnedCvForUpdate(User currentUser, UUID cvId) {
        return candidateCvRepository.findForUpdateByIdAndCandidate_User_Id(cvId, currentUser.getId())
                .orElseThrow(this::candidateCvNotFound);
    }

    private CandidateProfile getProfile(User currentUser) {
        return candidateProfileRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new DuplicateResourceException("Không tìm thấy hồ sơ ứng viên", HttpStatus.NOT_FOUND));
    }

    private String resolveTitle(String title, String fileName) {
        String cvTitle = StringUtils.hasText(title) ? title.strip() : StringUtils.stripFilenameExtension(fileName).strip();
        if (cvTitle.length() > 255 || cvTitle.codePoints().anyMatch(Character::isISOControl)) {
            throw new DuplicateResourceException("Tiêu đề CV không hợp lệ hoặc vượt quá 255 ký tự", HttpStatus.BAD_REQUEST);
        }
        return cvTitle.isEmpty() ? "CV" : cvTitle;
    }

    private String normalizeTargetPosition(String targetPosition) {
        if (targetPosition == null) {
            return null;
        }
        String position = targetPosition.strip();
        if (position.length() > 255 || position.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Vị trí ứng tuyển không hợp lệ hoặc vượt quá 255 ký tự");
        }
        return position.isEmpty() ? null : position;
    }

    private void registerUploadCleanup(String fileKey) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    try {
                        fileStorage.delete(fileKey);
                    } catch (IOException ex) {
                        log.error("Không thể dọn tệp CV {} sau khi giao dịch được hoàn tác", fileKey, ex);
                    }
                } else if (status == STATUS_UNKNOWN) {
                    log.warn("Chưa xác định kết quả giao dịch cho tệp CV {}. Kiểm tra cơ sở dữ liệu trước khi xóa.", fileKey);
                }
            }
        });
    }

    private CandidateCvSummaryResponse toSummary(CandidateCv cv) {
        return new CandidateCvSummaryResponse(
                cv.getId(), cv.getTitle(), cv.getTargetPosition(), cv.getCvType(), cv.getOriginalFileName(), cv.getMimeType(),
                cv.getFileSize(), cv.getIsDefault(), cv.getIsSearchable(), cv.getCreatedAt(), cv.getUpdatedAt());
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
        return new CandidateCvResponse(
                cv.getId(), cv.getTitle(), cv.getTargetPosition(), cv.getCvType(),
                Boolean.TRUE.equals(cv.getIsSearchable()), content, cv.getCreatedAt(), cv.getUpdatedAt());
    }

    private CandidateCvPrivacyResponse toPrivacyResponse(CandidateCv cv) {
        return new CandidateCvPrivacyResponse(cv.getId(), Boolean.TRUE.equals(cv.getIsSearchable()), cv.getUpdatedAt());
    }

    private DuplicateResourceException candidateCvNotFound() {
        return new DuplicateResourceException("Không tìm thấy CV", HttpStatus.NOT_FOUND);
    }

    private DuplicateResourceException cvNotFound() {
        return new DuplicateResourceException("Không tìm thấy CV online", HttpStatus.NOT_FOUND);
    }
}
