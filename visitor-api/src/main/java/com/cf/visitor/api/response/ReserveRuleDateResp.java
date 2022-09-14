package com.cf.visitor.api.response;

import lombok.Data;

@Data
public class ReserveRuleDateResp {

	private Long reserveRuleConfigId;

	private String ruleStartTm;

	private String ruleEndTm;

	private Integer ruleNumber;

}
