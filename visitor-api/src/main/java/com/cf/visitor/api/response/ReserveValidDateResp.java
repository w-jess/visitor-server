package com.cf.visitor.api.response;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ReserveValidDateResp {
    private String dateStr;
    private Date reserveDate;
    private List<ReserveValidTimeResp> children;
}
