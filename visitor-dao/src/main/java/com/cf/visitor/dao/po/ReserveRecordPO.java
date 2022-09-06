package com.cf.visitor.dao.po;

import java.util.Date;

public class ReserveRecordPO {
    private Long reserveRecordId;

    private Long userId;

    private Integer type;

    private Date reserveDate;

    private String reserveTime;

    private String name;

    private String tel;

    private Integer recNumber;

    private Boolean sex;

    private String idNo;

    private String recDesc;

    private String recBusiness;

    private String recWelcome;

    private Boolean speakNeed;

    private String department;

    private String depName;

    private String depTel;

    private String specialReq;

    private String reason;

    private Integer state;

    public Long getReserveRecordId() {
        return reserveRecordId;
    }

    public void setReserveRecordId(Long reserveRecordId) {
        this.reserveRecordId = reserveRecordId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Date getReserveDate() {
        return reserveDate;
    }

    public void setReserveDate(Date reserveDate) {
        this.reserveDate = reserveDate;
    }

    public String getReserveTime() {
        return reserveTime;
    }

    public void setReserveTime(String reserveTime) {
        this.reserveTime = reserveTime;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTel() {
        return tel;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public Integer getRecNumber() {
        return recNumber;
    }

    public void setRecNumber(Integer recNumber) {
        this.recNumber = recNumber;
    }

    public Boolean getSex() {
        return sex;
    }

    public void setSex(Boolean sex) {
        this.sex = sex;
    }

    public String getIdNo() {
        return idNo;
    }

    public void setIdNo(String idNo) {
        this.idNo = idNo;
    }

    public String getRecDesc() {
        return recDesc;
    }

    public void setRecDesc(String recDesc) {
        this.recDesc = recDesc;
    }

    public String getRecBusiness() {
        return recBusiness;
    }

    public void setRecBusiness(String recBusiness) {
        this.recBusiness = recBusiness;
    }

    public String getRecWelcome() {
        return recWelcome;
    }

    public void setRecWelcome(String recWelcome) {
        this.recWelcome = recWelcome;
    }

    public Boolean getSpeakNeed() {
        return speakNeed;
    }

    public void setSpeakNeed(Boolean speakNeed) {
        this.speakNeed = speakNeed;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getDepName() {
        return depName;
    }

    public void setDepName(String depName) {
        this.depName = depName;
    }

    public String getDepTel() {
        return depTel;
    }

    public void setDepTel(String depTel) {
        this.depTel = depTel;
    }

    public String getSpecialReq() {
        return specialReq;
    }

    public void setSpecialReq(String specialReq) {
        this.specialReq = specialReq;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }
}