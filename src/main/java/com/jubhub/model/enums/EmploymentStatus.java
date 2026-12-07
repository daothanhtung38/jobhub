package com.jubhub.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EmploymentStatus {
    OPEN_TO_WORK("Đang tìm việc"),
    NOT_LOOKING("Không tìm việc");

    private final String displayName;
}


