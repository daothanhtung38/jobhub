package com.jubhub.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum JobLevel {

    INTERN("Thực tập sinh"),

    FRESHER("Nhân viên mới"),

    JUNIOR("Nhân viên Junior"),

    MIDDLE("Nhân viên Middle"),

    SENIOR("Nhân viên Senior"),

    TEAM_LEAD("Trưởng nhóm"),

    MANAGER("Quản lý"),

    DIRECTOR("Giám đốc"),

    EXECUTIVE("Điều hành cấp cao");

    private final String displayName;
}
