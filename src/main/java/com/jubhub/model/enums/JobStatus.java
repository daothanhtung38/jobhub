package com.jubhub.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.Instant;

@Getter
@RequiredArgsConstructor
public enum JobStatus {
    DRAFT("Bản nháp"),
    PENDING_APPROVAL("Chờ duyệt"),
    PUBLISHED("Đang tuyển dụng"),
    PAUSED("Tạm dừng"),
    REJECTED("Bị từ chối"),
    CLOSED("Đã đóng"),
    EXPIRED("Hết hạn");

    private final String displayName;

    public JobStatus effectiveAt(Instant deadline, Instant now) {
        boolean expires = this == PUBLISHED || this == PAUSED;
        return expires && !deadline.isAfter(now) ? EXPIRED : this;
    }
}
