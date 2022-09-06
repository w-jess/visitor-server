package com.cf.uip.facade.bo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class ReserveRecordBO implements Serializable {
    private Long reserveRecordId;

	private Long userId;

	private Integer type;

    private Date reserveDate;

    private String reserveTime;

    private String recTime;

	private Integer state;

}
