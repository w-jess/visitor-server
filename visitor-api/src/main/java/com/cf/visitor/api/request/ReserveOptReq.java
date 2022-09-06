package com.cf.visitor.api.request;

import lombok.Data;

@Data
public class ReserveOptReq {

	private Long reserveRecordId;

	private String reason;

	private Integer state;

}
