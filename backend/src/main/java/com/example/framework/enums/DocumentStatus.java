package com.example.framework.enums;

/**
 * 文档状态枚举
 */
public enum DocumentStatus {
    DRAFT("draft", "草稿"),
    PENDING("pending", "待审核"),
    APPROVED("approved", "已通过"),
    REJECTED("rejected", "已拒绝"),
    ARCHIVED("archived", "已归档");

    private final String code;
    private final String desc;

    DocumentStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static DocumentStatus fromCode(String code) {
        for (DocumentStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return DRAFT;
    }
}
