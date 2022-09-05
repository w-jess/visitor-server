package com.cf.visitor.api.request;

import lombok.Data;

import java.util.List;

@Data
public class ReserveRuleSaveReq {
	private List<ReserveRuleAddReq> addList;

	private List<Long> deleteList;

}
