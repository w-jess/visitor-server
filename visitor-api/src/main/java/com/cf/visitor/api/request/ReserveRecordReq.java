package com.cf.visitor.api.request;

import com.cf.support.result.PageRequest;
import lombok.Data;

import java.util.Date;

@Data
public class ReserveRecordReq extends PageRequest {

    private Long reserveRecordId;

    private Long userId;

    /**
     * 类型(1:个人，2:工业旅游，3:业务来访，4:参观交流，5:政务参观，6:其他)
     */
    private Integer type;

    private Date reserveDate;

    private String reserveTime;

    private String name;

    private String tel;

    private Integer recNumber;

    private int sex;

    private String idNo;

    private String recDesc;

    private String recBusiness;

    private String recWelcome;

    private int speakNeed;

    private String department;

    private String depName;

    private String depTel;

    private String specialReq;
}
