package com.cf.uip.facade.dto;

import lombok.Data;

import java.util.Date;

@Data
public class ReserveRuleAddDTO {
	private Date ruleDate;

	private String ruleStartTm;

	private String ruleEndTm;

	private Integer ruleNumber;
}
