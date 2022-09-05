package com.cf.visitor.dao.mapper;

import com.cf.visitor.dao.po.ReserveRulePO;

import java.util.Date;
import java.util.List;

public interface ReserveRuleMapper {
    // 查询所有日期大于当前日期的可选日期
    List<ReserveRulePO> queryAllDate ();

    // 查询日期等于当前日期的时间段
    List<ReserveRulePO> queryTimeByDate(Date ruleDate);
}
