package com.cf.visitor.api.response;

import lombok.Data;

import java.util.Date;

@Data
public class ReserveRecordResp {
    private Long reserveRecordId;

    private Integer type;

    private Date reserveDate;

    private String reserveTime;

    private Integer state;

}