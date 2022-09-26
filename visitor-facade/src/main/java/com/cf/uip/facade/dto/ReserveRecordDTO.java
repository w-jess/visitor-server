package com.cf.uip.facade.dto;

import com.cf.support.result.PageRequest;
import lombok.Data;

import java.util.Date;

@Data
public class ReserveRecordDTO extends PageRequest {
    /**
     * 预约记录id
     */
    private Long reserveRecordId;

    /**
     * userid
     */
    private Long userId;

    /**
     * 类型(1:个人，2:工业旅游，3:业务来访，4:参观交流，5:政务参观，6:其他)
     */
    private Integer type;

    /**
     * 预约日期
     */
    private Date reserveDate;

    /**
     * 预约时间
     */
    private String reserveTime;

    /**
     * 姓名
     */
    private String name;

    /**
     * 电话
     */
    private String tel;

    /**
     * 人数
     */
    private Integer recNumber;

    /**
     * 个人:性别(0:男，1:女)
     */
    private Integer sex;

    /**
     * 个人:身份证
     */
    private String idNo;

    /**
     * 描述
     */
    private String recDesc;

    /**
     * 来访者单位
     */
    private String recBusiness;

    /**
     * 欢迎词
     */
    private String recWelcome;

    /**
     * 讲解需求(0:不需要，1:需要)
     */
    private Integer speakNeed;

    private String speakerName;

    private String adminNotes;

    /**
     * 对接人部门
     */
    private String department;

    /**
     * 对接人姓名
     */
    private String depName;

    /**
     * 对接人电话
     */
    private String depTel;

    /**
     * 特殊要求
     */
    private String specialReq;

    /**
     * 拒绝原因
     */
    private String reason;

    /**
     * 状态(1:未审核，2:已通过，3:已拒绝，4:已到达，5:已取消，6:已评价)
     */
    private Integer state;

}
