package com.cf.uip.facade.bo;

import lombok.Data;

import java.util.Date;

@Data
public class ReserveRuleBO {
    private Long reserveRuleConfigId;

    private Date ruleDate;

    private String ruleTime;

    private Integer ruleNumber;
}
