package com.cf.visitor.api.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@ApiModel("添加Ecu请求参数")
public class AddEcuReq {

    @ApiModelProperty("工厂标识")
    @NotBlank(message = "工厂标识不能为空")
    private String factoryNo;
    @ApiModelProperty("车辆识别号")
    @NotBlank(message = "车辆识别号不能为空")
    private String vin;
    @NotBlank(message = "更新时间不能为空")
    @ApiModelProperty("更新时间")
    private String updateTime;
    @Valid
    @NotNull(message = "ecuItems不能为空")
    @ApiModelProperty("ecu项")
    private List<AddEcuItemsReq> ecuItems;

    public String getFactoryNo() {
        return factoryNo;
    }

    public void setFactoryNo(String factoryNo) {
        this.factoryNo = factoryNo;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public List<AddEcuItemsReq> getEcuItems() {
        return ecuItems;
    }

    public void setEcuItems(List<AddEcuItemsReq> ecuItems) {
        this.ecuItems = ecuItems;
    }
}