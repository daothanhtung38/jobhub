package com.jubhub.controller;

import com.jubhub.service.implement.CompanyRecruiterService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Tag(name = "Phân công nhà tuyển dụng")
@RequestMapping("/api/admin/companies/{companyId}/recruiters/{recruiterId}")
@RequiredArgsConstructor
public class CompanyRecruiterAdminController {
    private final CompanyRecruiterService service;

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> assign(@PathVariable UUID companyId, @PathVariable UUID recruiterId,
                                       @RequestParam(required = false) Boolean canPublishJobs,
                                       @RequestParam(required = false) Boolean canManageCompany) {
        service.assign(companyId, recruiterId, canPublishJobs, canManageCompany);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> remove(@PathVariable UUID companyId, @PathVariable UUID recruiterId) {
        service.remove(companyId, recruiterId);
        return ResponseEntity.noContent().build();
    }
}
