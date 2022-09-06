package com.cf.uip.facade.enums;

public enum StateEnum {
    STATE_UNREVIEWED(1, "未审核"),
    STATE_PASSED(2, "已通过"),
    STATE_REJECTED(3, "已拒绝"),
    STATE_CANCELLED(4, "已取消"),
    STATE_ARRIVED(5, "已到达"),
    STATE_EVALUATED(6, "已评价"),
    STATE_TO_BE_CANCELLED(7, "取消"),
    STATE_TO_BE_EVALUATED(8, "评价");
    private Integer index;
    private String name;

    StateEnum(Integer index, String name) {
        this.index = index;
        this.name = name;
    }

    public int getCode() {
        return index;
    }
}
