package com.jubhub.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProfileVisibility {
    PUBLIC("Công khai"),

    RECRUITERS_ONLY("Chỉ nhà tuyển dụng"),

    PRIVATE("Riêng tư");

    private final String displayName;
}


