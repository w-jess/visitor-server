package com.cf.visitor.api.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;

@ApiModel("添加Ecu请求项参数")
public class AddEcuItemsReq {

    @NotBlank(message = "ECU名称不能为空")
    @ApiModelProperty("ECU名称")
    private String ecuName;
    @ApiModelProperty("零件号")
    private String ecuPn;
    @ApiModelProperty("供应商名称")
    private String ecuSupName;
    @ApiModelProperty("硬件版本号")
    private String ecuHwVn;
    @ApiModelProperty("软件版本号")
    private String ecuSwVn;
    @ApiModelProperty("诊断请求ID")
    private String ecuReqId;
    @ApiModelProperty("诊断响应ID")
    private String ecuResId;
    @ApiModelProperty("MMI UUID")
    private String mmiUuid;
    @ApiModelProperty("MMI MCU 版本")
    private String mmiMcuVn;
    @ApiModelProperty("平台名称")
    private String ecuSystemName;

    public String getEcuName() {
        return ecuName;
    }

    public void setEcuName(String ecuName) {
        this.ecuName = ecuName;
    }

    public String getEcuPn() {
        return ecuPn;
    }

    public void setEcuPn(String ecuPn) {
        this.ecuPn = ecuPn;
    }

    public String getEcuSupName() {
        return ecuSupName;
    }

    public void setEcuSupName(String ecuSupName) {
        this.ecuSupName = ecuSupName;
    }

    public String getEcuHwVn() {
        return ecuHwVn;
    }

    public void setEcuHwVn(String ecuHwVn) {
        this.ecuHwVn = ecuHwVn;
    }

    public String getEcuSwVn() {
        return ecuSwVn;
    }

    public void setEcuSwVn(String ecuSwVn) {
        this.ecuSwVn = ecuSwVn;
    }

    public String getEcuReqId() {
        return ecuReqId;
    }

    public void setEcuReqId(String ecuReqId) {
        this.ecuReqId = ecuReqId;
    }

    public String getEcuResId() {
        return ecuResId;
    }

    public void setEcuResId(String ecuResId) {
        this.ecuResId = ecuResId;
    }

    public String getMmiUuid() {
        return mmiUuid;
    }

    public void setMmiUuid(String mmiUuid) {
        this.mmiUuid = mmiUuid;
    }

    public String getMmiMcuVn() {
        return mmiMcuVn;
    }

    public void setMmiMcuVn(String mmiMcuVn) {
        this.mmiMcuVn = mmiMcuVn;
    }

    public String getEcuSystemName() {
        return ecuSystemName;
    }

    public void setEcuSystemName(String ecuSystemName) {
        this.ecuSystemName = ecuSystemName;
    }
}