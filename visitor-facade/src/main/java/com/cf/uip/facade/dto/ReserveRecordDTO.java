package com.cf.uip.facade.dto;

import com.cf.support.result.PageRequest;
import lombok.Data;

import java.util.Date;

@Data
public class ReserveRecordDTO extends PageRequest {

    private Long reserveRecordId;

    private Long userId;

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

    private String reason;

    private Integer state;

}
