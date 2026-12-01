package com.jubhub.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum LanguageProficiencyLevel {

    BEGINNER("Cơ bản"),

    ELEMENTARY("Sơ cấp"),

    INTERMEDIATE("Trung cấp"),

    UPPER_INTERMEDIATE("Trung cấp cao"),

    ADVANCED("Nâng cao"),

    PROFICIENT("Thành thạo"),

    NATIVE("Bản ngữ");

    private final String displayName;
}