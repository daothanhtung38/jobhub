package com.jubhub.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum JobStatus {
    DRAFT("Bản nháp"),
    PENDING("Chờ duyệt"),
    PUBLISHED("Đang tuyển dụng"),
    REJECTED("Bị từ chối"),
    CLOSED("Đã đóng"),
    EXPIRED("Hết hạn");

    private final String displayName;
}
