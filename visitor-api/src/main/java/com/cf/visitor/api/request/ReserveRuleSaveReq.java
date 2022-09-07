package com.cf.visitor.api.request;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ReserveRuleSaveReq {

	private Date ruleDate;

	private List<ReserveRuleAddReq> saveList;

}
