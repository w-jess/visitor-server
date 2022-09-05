package com.cf.visitor.dao.po;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;


@Data
public class ReserveRulePO implements Serializable {

    /**
     * 规则id
     */
    private Long reserveRuleConfigId;

    /**
     * 日期
     */
    private Date ruleDate;

    /**
     * 时间
     */
    private String ruleStartTm;

    private String ruleEndTm;

    /**
     * 限制人数
     */
    private Integer ruleNumber;

}
