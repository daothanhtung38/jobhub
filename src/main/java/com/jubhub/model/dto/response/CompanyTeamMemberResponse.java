package com.jubhub.model.dto.response;

import java.util.UUID;

public record CompanyTeamMemberResponse(UUID recruiterId, String name, String email,
                                        boolean canPublishJobs, boolean canManageCompany) {
}
