package com.cf.visitor.dao.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cf.visitor.dao.po.ReserveRuleConfigPO;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface ReserveRuleConfigPOMapper {

    IPage<Date> getRuleRecords(Page<?> page);

    int insertList(@Param("list") List<ReserveRuleConfigPO> list);

    int deleteList(@Param("list") List<Long> list);

    int countByDate(@Param("ruleDate") Date ruleDate);

    List<ReserveRuleConfigPO> getRuleRecordsByDate(@Param("ruleDate") Date ruleDate);

    List<Long> getIdsByDate(@Param("ruleDate") Date ruleDate);

    List<ReserveRuleConfigPO> getRuleRecordsByIds(@Param("list") List<Long> list);

    ReserveRuleConfigPO selectByPrimaryKey(@Param("reserveRuleConfigId") Long reserveRuleConfigId);

    int updateRecords(@Param("list") List<ReserveRuleConfigPO> list);

    // 查询所有日期大于当前日期的可选日期
    List<ReserveRuleConfigPO> queryDatesBiggerThanNow();

    // 查询日期等于当前日期的时间段
    List<ReserveRuleConfigPO> queryTimeByDate(Date ruleDate);

}