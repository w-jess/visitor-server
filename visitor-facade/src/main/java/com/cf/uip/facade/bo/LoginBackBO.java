package com.cf.uip.facade.bo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

/**
 * @Classname LoginBackDTO
 * @Description
 * @Date 2021/2/9 11:25
 * @Created by zsz
 */
@Data
@ApiModel("登陆返回信息")
public class LoginBackBO implements Serializable {
    private static final long serialVersionUID = -8965779987437724291L;

    private String token;

    private String adminName;
    private Integer isSuper;

}
