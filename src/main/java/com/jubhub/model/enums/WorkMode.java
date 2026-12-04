package com.jubhub.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WorkMode {

    ONSITE("Làm việc tại văn phòng"),

    REMOTE("Làm việc từ xa"),

    HYBRID("Làm việc kết hợp");

    private final String displayName;
}
