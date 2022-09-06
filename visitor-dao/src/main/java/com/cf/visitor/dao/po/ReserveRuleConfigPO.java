package com.cf.visitor.dao.po;

import java.util.Date;

public class ReserveRuleConfigPO {
    private Long reserveRuleConfigId;

    private Date ruleDate;

    private String ruleStartTm;

    private String ruleEndTm;

    private Integer ruleNumber;

    public Long getReserveRuleConfigId() {
        return reserveRuleConfigId;
    }

    public void setReserveRuleConfigId(Long reserveRuleConfigId) {
        this.reserveRuleConfigId = reserveRuleConfigId;
    }

    public Date getRuleDate() {
        return ruleDate;
    }

    public void setRuleDate(Date ruleDate) {
        this.ruleDate = ruleDate;
    }

    public String getRuleStartTm() {
        return ruleStartTm;
    }

    public void setRuleStartTm(String ruleStartTm) {
        this.ruleStartTm = ruleStartTm;
    }

    public String getRuleEndTm() {
        return ruleEndTm;
    }

    public void setRuleEndTm(String ruleEndTm) {
        this.ruleEndTm = ruleEndTm;
    }

    public Integer getRuleNumber() {
        return ruleNumber;
    }

    public void setRuleNumber(Integer ruleNumber) {
        this.ruleNumber = ruleNumber;
    }
}