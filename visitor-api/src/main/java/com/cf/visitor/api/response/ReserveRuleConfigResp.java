package com.cf.visitor.api.response;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ReserveRuleConfigResp {

	private Date ruleDate;

	private List<ReserveRuleDateResp> dateList;

}
