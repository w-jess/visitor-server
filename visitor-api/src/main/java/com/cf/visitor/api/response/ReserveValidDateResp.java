package com.cf.visitor.api.response;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ReserveValidDateResp {
    private String text;
    private Date value;
    private List<ReserveValidTimeResp> children;
}
