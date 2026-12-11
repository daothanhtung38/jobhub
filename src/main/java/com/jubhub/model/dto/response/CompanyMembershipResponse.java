package com.jubhub.model.dto.response;

import java.util.UUID;

public record CompanyMembershipResponse(UUID companyId, String companyName, boolean canPublishJobs,
                                        boolean canManageCompany) {
}
