package com.cf.uip.facade.bo;

import lombok.Data;

import java.util.Date;

@Data
public class ReserveRecordBO {

	private Date reserveDate;

	private String reserveTime;

	private Long reserveRecordId;

	private Long userId;

	private Integer type;

	private String recTime;

	private String name;

	private String tel;

	private Integer recNumber;

	private Integer sex;

	private String idNo;

	private String recDesc;

	private String recBusiness;

	private String recWelcome;

	private Integer speakNeed;

	private String department;

	private String depName;

	private String depTel;

	private String specialReq;

	private String reason;

	private Integer state;

	private Integer optState;

	private Integer evaluateRank;

	private String evaluateDesc;

	private String speakerName; // 讲解人

	private String adminNotes; // 管理员备注
}
