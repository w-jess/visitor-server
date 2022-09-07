package com.cf.uip.facade.bo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ReserveRuleConfigBO {

	private Date ruleDate;

	private List<ReserveRuleDateBO> dateList;

}
