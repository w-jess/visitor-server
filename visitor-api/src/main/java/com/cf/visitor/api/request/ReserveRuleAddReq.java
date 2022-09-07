package com.cf.visitor.api.request;

import lombok.Data;

@Data
public class ReserveRuleAddReq {

	private Integer optId;

	private Long reserveRuleConfigId;

	private String ruleStartTm;

	private String ruleEndTm;

	private Integer ruleNumber;

}
