package com.cf.uip.facade.enums;

public enum OptEnum {
	NO_OPT(0, "不操作"),

	ADD_OPT(1, "新增操作"),

	UPDATE_OPT(2, "修改操作");

	private Integer Index;
	private String name;

	OptEnum(Integer index, String name) {
		Index = index;
		this.name = name;
	}

	public Integer getIndex() {
		return Index;
	}

	public void setIndex(Integer index) {
		Index = index;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}
