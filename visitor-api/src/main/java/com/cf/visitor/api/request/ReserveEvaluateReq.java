package com.cf.visitor.api.request;

import lombok.Data;

@Data
public class ReserveEvaluateReq {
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
