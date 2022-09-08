package com.cf.uip.facade.enums;

public enum OptTipsEnum {
	NO_EXISTENT(1, "该条记录不存在"),

	NO_REASON(2, "拒绝原因不能为空"),

	UNREVIEWED_TIPS(3, "未审核状态下只能进行查看,通过或拒绝操作"),

	PASSED_TIPS(4, "已通过状态下只能进行查看和取消操作"),

	ELSE_TIPS(5, "该状态下只能进行查看操作");

	private Integer code;

	private String msg;

	OptTipsEnum(Integer code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}
}
