package com.cf.uip.facade.bo;

import lombok.Data;

import java.util.Date;

@Data
public class ReserveRuleDateBO {

	private Long reserveRuleConfigId;

	private Date ruleDate;

	private String ruleStartTm;

	private String ruleEndTm;

	private String ruleTime;

	private Integer ruleNumber;

}
