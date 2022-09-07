package com.cf.visitor.dao.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cf.visitor.dao.po.ReserveRuleConfigPO;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface ReserveRuleConfigPOMapper {

    IPage<ReserveRuleConfigPO> getRuleRecords(Page<?> page);

    int insertList(@Param("list") List<ReserveRuleConfigPO> list);

    int deleteList(@Param("list") List<Long> list);

    int countByDate(@Param("ruleDate") Date ruleDate);

    List<ReserveRuleConfigPO> getRuleRecordsByDate(@Param("ruleDate") Date ruleDate);

    List<Long> getIdsByDate(@Param("ruleDate") Date ruleDate);

    List<ReserveRuleConfigPO> getRuleRecordsByIds(@Param("list") List<Long> list);

    ReserveRuleConfigPO selectByPrimaryKey(@Param("reserveRuleConfigId") Long reserveRuleConfigId);

    int updateRecords(@Param("list") List<ReserveRuleConfigPO> list);

}