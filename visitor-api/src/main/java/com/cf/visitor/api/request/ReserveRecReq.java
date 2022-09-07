package com.cf.visitor.api.request;

import com.cf.support.result.PageRequest;
import lombok.Data;

import java.util.Date;

@Data
public class ReserveRecReq extends PageRequest {

	private Integer type;

	private String name;

	private String depName;

	private Date reserveDate;

	private Integer state;

}
