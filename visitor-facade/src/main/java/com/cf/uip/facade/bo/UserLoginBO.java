package com.cf.uip.facade.bo;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserLoginBO implements Serializable {

    private Long userId;

    private String openId;

    private String token;
}
