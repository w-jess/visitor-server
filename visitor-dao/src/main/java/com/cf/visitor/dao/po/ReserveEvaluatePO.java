package com.cf.visitor.dao.po;

import lombok.Data;

import java.io.Serializable;

@Data
public class ReserveEvaluatePO implements Serializable {
    /**
     * 评价id
     */
    private Long reserveEvaluateId;

    /**
     * 预约记录id
     */
    private Long reserveRecordId;

    /**
     * userid
     */
    private Long userId;

    /**
     * 等级(1:满意，2:一般，3:不满意)
     */
    private Integer evaluateRank;

    /**
     * 评价描述
     */
    private String evaluateDesc;
}
