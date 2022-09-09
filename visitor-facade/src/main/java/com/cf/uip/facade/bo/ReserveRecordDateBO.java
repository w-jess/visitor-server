package com.cf.uip.facade.bo;

import lombok.Data;

import java.util.Date;

@Data
public class ReserveRecordDateBO {

	private Date reserveDate;

	private String reserveTime;

	private Integer type;

	private Integer recNumber;

	private String recBusiness;

}
