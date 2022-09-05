package com.cf.visitor.dao.mapper;

import com.cf.visitor.dao.po.ReserveEvaluatePO;

public interface ReserveEvaluateMapper {
    Integer insert(ReserveEvaluatePO reserveEvaluatePO);

    // 根据reserveRecordId查询，是否已评价
    ReserveEvaluatePO queryEvaluateByReserveEvaluate(Long reserveRecordId);
}