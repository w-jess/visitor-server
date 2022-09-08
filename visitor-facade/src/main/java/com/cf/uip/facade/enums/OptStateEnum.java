package com.cf.uip.facade.enums;

public enum OptStateEnum {
    STATE_ARRIVED(1, "已到达"),
    STATE_EVALUATED(2, "已评价"),
    STATE_TO_BE_CANCELLED(3, "取消"),
    STATE_TO_BE_EVALUATED(4, "评价");
    private Integer index;
    private String name;

    OptStateEnum(Integer index, String name) {
        this.index = index;
        this.name = name;
    }

    public int getCode() {
        return index;
    }
}
