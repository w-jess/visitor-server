package com.cf.visitor.api.response;

import lombok.Data;

import java.util.Date;

@Data
public class ReserveRuleConfigResp {

	private Long reserveRuleConfigId;

	private Date ruleDate;

	private String ruleTime;

	private Integer ruleNumber;

}
