package com.cf.uip.facade.enums;

public enum TypeEnum {
    TYPE_PERSONAL(1, "个人"),
    TYPE_INDUSTRIAL_TOURISM(2, "研学实践"),
    TYPE_BUSINESS_VISIT(3, "业务来访"),
    TYPE_VISIT_AND_COMMUNICATION(4, "参观交流"),
    TYPE_GOVERNMENT_VISIT(5, "政务来访"),
    TYPE_OTHER(6, "其他");

    private Integer code;
    private String name;

    TypeEnum(Integer index, String name) {
        this.code = index;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public static String getName(Integer code) {
        TypeEnum[] typeEnums = values();
        for (TypeEnum carTypeEnum : typeEnums) {
            if (carTypeEnum.getCode().equals(code)) {
                return carTypeEnum.name;
            }
        }
        return null;
    }
}
