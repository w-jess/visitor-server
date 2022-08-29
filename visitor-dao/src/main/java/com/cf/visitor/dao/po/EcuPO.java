package com.cf.visitor.dao.po;

public class EcuPO {
    private Long vinEcuId;

    private String factoryNo;

    private String vin;

    private String updateTime;

    public Long getVinEcuId() {
        return vinEcuId;
    }

    public void setVinEcuId(Long vinEcuId) {
        this.vinEcuId = vinEcuId;
    }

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
}