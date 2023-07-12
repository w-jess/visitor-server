package com.cf.uip.facade.facade;


import com.cf.support.result.Result;
import com.cf.uip.facade.bo.LoginBackBO;

/**
 * @author weihui
 * @date 2020/10/17
 */
public interface AdminUserFacade {
    Result<LoginBackBO> login(String emplNo, String password);

    Result logout(String adminId);

    Result updatePwd(String emplNo, String oldPassword,String newPassword);

}
