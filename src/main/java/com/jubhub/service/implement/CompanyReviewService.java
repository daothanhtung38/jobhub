package com.jubhub.service.implement;

import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.model.dto.request.CompanyRegistrationRequest;
import com.jubhub.model.dto.request.CompanyReviewDecision;
import com.jubhub.model.dto.response.CandidateCvDownload;
import com.jubhub.model.dto.response.CompanyDetailResponse;
import com.jubhub.model.dto.response.CompanyMembershipResponse;
import com.jubhub.model.dto.response.CompanyReviewResponse;
import com.jubhub.model.dto.response.PageResponse;
import com.jubhub.mapper.JobMapper;
import com.jubhub.model.entity.Company;
import com.jubhub.model.entity.CompanyReviewDocument;
import com.jubhub.model.entity.CompanyReviewRequest;
import com.jubhub.model.entity.User;
import com.jubhub.model.enums.CompanyReviewStatus;
import com.jubhub.model.enums.CompanyReviewType;
import com.jubhub.respository.CompanyRecruiterRepository;
import com.jubhub.respository.CompanyRepository;
import com.jubhub.respository.CompanyReviewDocumentRepository;
import com.jubhub.respository.CompanyReviewRequestRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompanyReviewService {
    private final CompanyRepository companies;
    private final CompanyRecruiterRepository memberships;
    private final CompanyReviewRequestRepository requests;
    private final CompanyReviewDocumentRepository documents;
    private final CompanyRecruiterService recruiterService;
    private final CandidateCvPdfValidator pdfValidator;
    private final JobMapper jobMapper;

    @Transactional
    public CompanyReviewResponse register(User recruiter, CompanyRegistrationRequest form) {
        String taxCode = form.taxCode().toUpperCase(Locale.ROOT);
        Company company = companies.findForUpdateByTaxCode(taxCode)
                .map(existing -> allowResubmission(existing, recruiter.getId()))
                .orElseGet(() -> Company.builder().taxCode(taxCode).build());
        CandidateCvPdfValidator.PdfUpload proof = validateProof(form.document());
        company.setName(form.name().strip());
        company.setContactEmail(form.contactEmail().strip());
        company.setAddress(form.address().strip());
        company.setDescription(form.description().strip());
        company.setWebsite(form.website());
        try {
            company = companies.saveAndFlush(company);
        } catch (DataIntegrityViolationException ex) {
            if (ex.getCause() instanceof ConstraintViolationException constraint
                    && "uq_companies_tax_code".equals(constraint.getConstraintName())) {
                throw conflict("Mã số thuế đã có hồ sơ doanh nghiệp");
            }
            throw ex;
        }
        return submit(company, recruiter, CompanyReviewType.VERIFY_COMPANY, null, proof);
    }

    @Transactional
    public CompanyReviewResponse join(User recruiter, UUID companyId, String note, MultipartFile document) {
        Company company = lockCompany(companyId);
        if (!Boolean.TRUE.equals(company.getVerified())) {
            throw conflict("Doanh nghiệp đang chờ xác minh");
        }
        if (memberships.existsByCompanyIdAndRecruiterId(companyId, recruiter.getId())) {
            throw conflict("Bạn đã là thành viên của doanh nghiệp");
        }
        if (requests.existsByCompany_IdAndRecruiter_IdAndStatus(companyId, recruiter.getId(), CompanyReviewStatus.PENDING)) {
            throw conflict("Yêu cầu tham gia doanh nghiệp đang chờ duyệt");
        }
        return submit(company, recruiter, CompanyReviewType.JOIN_COMPANY, note, validateProof(document));
    }

    @Transactional(readOnly = true)
    public PageResponse<CompanyDetailResponse> directory(String keyword, int page, int size) {
        return PageResponse.from(companies.findByVerifiedTrueAndNameContainingIgnoreCase(keyword.strip(),
                PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 50), Sort.by("name", "id")))
                .map(jobMapper::toCompanyDetailResponse));
    }

    @Transactional(readOnly = true)
    public List<CompanyMembershipResponse> memberships(UUID recruiterId) {
        return memberships.findMemberships(recruiterId);
    }

    @Transactional(readOnly = true)
    public PageResponse<CompanyReviewResponse> myRequests(UUID recruiterId, int page, int size) {
        return PageResponse.from(requests.findByRecruiter_Id(recruiterId, paging(page, size))
                .map(this::toRecruiterResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<CompanyReviewResponse> adminRequests(CompanyReviewStatus status, int page, int size) {
        return PageResponse.from(requests.findByStatus(status, paging(page, size))
                .map(request -> toResponse(request, true)));
    }

    @Transactional(readOnly = true)
    public CandidateCvDownload ownDocument(UUID recruiterId, UUID requestId) {
        return download(requests.findByIdAndRecruiter_Id(requestId, recruiterId)
                .orElseThrow(this::requestNotFound));
    }

    @Transactional(readOnly = true)
    public CandidateCvDownload document(UUID requestId) {
        return download(requests.findById(requestId).orElseThrow(this::requestNotFound));
    }

    @Transactional
    public CompanyReviewResponse review(UUID adminId, UUID requestId, CompanyReviewDecision decision) {
        CompanyReviewRequest request = requests.findForUpdateById(requestId).orElseThrow(this::requestNotFound);
        if (request.getStatus() != CompanyReviewStatus.PENDING) {
            throw conflict("Yêu cầu này đã được xét duyệt");
        }
        if (decision.approved()) {
            Company company = lockCompany(request.getCompany().getId());
            if (request.getType() == CompanyReviewType.VERIFY_COMPANY) {
                company.setVerified(true);
            }
            recruiterService.assign(company.getId(), request.getRecruiter().getId(),
                    Boolean.TRUE.equals(decision.canPublishJobs()),
                    request.getType() == CompanyReviewType.VERIFY_COMPANY ? Boolean.TRUE : null);
        }
        request.setStatus(decision.approved() ? CompanyReviewStatus.APPROVED : CompanyReviewStatus.REJECTED);
        request.setReviewNote(decision.reviewNote());
        request.setReviewedBy(adminId);
        request.setReviewedAt(Instant.now());
        return toResponse(request, true);
    }

    private Company allowResubmission(Company company, UUID recruiterId) {
        if (!Boolean.TRUE.equals(company.getVerified())) {
            boolean canRetry = requests.findFirstByCompany_IdAndTypeOrderByCreatedAtDesc(
                            company.getId(), CompanyReviewType.VERIFY_COMPANY)
                    .filter(request -> request.getRecruiter().getId().equals(recruiterId))
                    .filter(request -> request.getStatus() == CompanyReviewStatus.REJECTED)
                    .isPresent();
            if (canRetry) {
                return company;
            }
        }
        throw conflict("Mã số thuế đã có hồ sơ doanh nghiệp. Hãy gửi yêu cầu tham gia nếu công ty đã được duyệt");
    }

    private CompanyReviewResponse submit(Company company, User recruiter, CompanyReviewType type,
                                         String note, CandidateCvPdfValidator.PdfUpload proof) {
        CompanyReviewRequest request = requests.saveAndFlush(CompanyReviewRequest.builder()
                .company(company)
                .recruiter(recruiter)
                .type(type)
                .note(note)
                .documentFilename(proof.fileName())
                .build());
        documents.save(new CompanyReviewDocument(request.getId(), proof.bytes()));
        return toRecruiterResponse(request);
    }

    private CandidateCvPdfValidator.PdfUpload validateProof(MultipartFile document) {
        return pdfValidator.validate(document, "tài liệu xác minh");
    }

    private Company lockCompany(UUID companyId) {
        return companies.findForUpdateById(companyId)
                .orElseThrow(() -> new DuplicateResourceException("Không tìm thấy doanh nghiệp", HttpStatus.NOT_FOUND));
    }

    private CandidateCvDownload download(CompanyReviewRequest request) {
        byte[] bytes = documents.findById(request.getId()).orElseThrow(this::requestNotFound).getPdfContent();
        return new CandidateCvDownload(request.getDocumentFilename(), bytes.length, new ByteArrayResource(bytes));
    }

    private CompanyReviewResponse toRecruiterResponse(CompanyReviewRequest request) {
        return toResponse(request, request.getType() == CompanyReviewType.VERIFY_COMPANY);
    }

    private CompanyReviewResponse toResponse(CompanyReviewRequest request, boolean includeCompanyContact) {
        Company c = request.getCompany();
        User applicant = request.getRecruiter();
        return new CompanyReviewResponse(request.getId(), c.getId(), c.getName(),
                includeCompanyContact ? c.getTaxCode() : null, includeCompanyContact ? c.getContactEmail() : null,
                c.getAddress(), c.getWebsite(), c.getDescription(), applicant.getId(), applicant.getFullName(),
                request.getType(), request.getStatus(), request.getNote(), request.getDocumentFilename(),
                request.getReviewNote(), request.getReviewedAt(), request.getCreatedAt());
    }

    private PageRequest paging(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 50),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
    }

    private DuplicateResourceException requestNotFound() {
        return new DuplicateResourceException("Không tìm thấy hồ sơ xét duyệt", HttpStatus.NOT_FOUND);
    }

    private DuplicateResourceException conflict(String message) {
        return new DuplicateResourceException(message, HttpStatus.CONFLICT);
    }
}
