package com.cf.uip.facade.dto;

import lombok.Data;

@Data
public class ReserveRuleAddDTO {

	private Long reserveRuleConfigId;

	private String ruleStartTm;

	private String ruleEndTm;

	private Integer ruleNumber;

}
