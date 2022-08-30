package com.cf.visitor.dao.po;

import java.util.Date;

public class UserPO  {
    private Long userId;

    /**
     * 微信openId
     */
    private String openId;

    /**
     * 1-正常
     */
    private Integer state;

    /**
     * 最后活跃时间
     */
    private Date lastActiveAt;



    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }

    public Date getLastActiveAt() {
        return lastActiveAt;
    }

    public void setLastActiveAt(Date lastActiveAt) {
        this.lastActiveAt = lastActiveAt;
    }
}