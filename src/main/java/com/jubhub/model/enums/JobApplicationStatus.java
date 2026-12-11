package com.jubhub.model.enums;

import java.util.Map;

public enum JobApplicationStatus {
    APPLIED,
    REVIEWING,
    SHORTLISTED,
    INTERVIEW,
    OFFERED,
    HIRED,
    REJECTED,
    WITHDRAWN;

    private static final Map<JobApplicationStatus, JobApplicationStatus> NEXT_STAGE = Map.of(
            APPLIED, REVIEWING,
            REVIEWING, SHORTLISTED,
            SHORTLISTED, INTERVIEW,
            INTERVIEW, OFFERED,
            OFFERED, HIRED
    );

    public boolean canBeUpdatedByRecruiter(JobApplicationStatus next) {
        return next != null && next != WITHDRAWN
                && (this == next || NEXT_STAGE.get(this) == next
                || next == REJECTED && NEXT_STAGE.containsKey(this));
    }

    public boolean canBeWithdrawnByApplicant() {
        return this == WITHDRAWN || NEXT_STAGE.containsKey(this);
    }

    public String notificationMessage(String jobTitle) {
        return switch (this) {
            case APPLIED -> "Bạn đã ứng tuyển thành công vào vị trí " + jobTitle + ".";
            case REVIEWING -> "Nhà tuyển dụng đang xem xét hồ sơ của bạn cho vị trí " + jobTitle + ".";
            case SHORTLISTED -> "Hồ sơ của bạn phù hợp với vị trí " + jobTitle + ".";
            case INTERVIEW -> "Bạn được mời phỏng vấn cho vị trí " + jobTitle + ".";
            case OFFERED -> "Bạn đã nhận được lời mời làm việc cho vị trí " + jobTitle + ".";
            case HIRED -> "Nhà tuyển dụng đã xác nhận bạn nhận việc ở vị trí " + jobTitle + ".";
            case REJECTED -> "Hồ sơ của bạn cho vị trí " + jobTitle + " đã bị từ chối.";
            case WITHDRAWN -> "Bạn đã rút hồ sơ ứng tuyển vào vị trí " + jobTitle + ".";
        };
    }
}
