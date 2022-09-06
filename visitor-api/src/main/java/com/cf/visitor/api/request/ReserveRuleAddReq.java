package com.cf.visitor.api.request;

import lombok.Data;

import java.util.Date;

@Data
public class ReserveRuleAddReq {

	private Date ruleDate;

	private String ruleStartTm;

	private String ruleEndTm;

	private Integer ruleNumber;

}
