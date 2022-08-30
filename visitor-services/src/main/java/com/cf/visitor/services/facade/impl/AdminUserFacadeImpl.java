package com.cf.visitor.services.facade.impl;


import com.alibaba.fastjson.JSONObject;
import com.cf.support.authertication.token.TokenManager;
import com.cf.support.authertication.token.dto.AdminSessionDTO;
import com.cf.support.result.Result;
import com.cf.uip.facade.bo.LoginBackBO;
import com.cf.uip.facade.facade.AdminUserFacade;
import com.cf.visitor.dao.po.AdminUser;
import com.cf.visitor.services.service.AdminUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;

/**
 * @author weihui
 * @date 2020/10/17
 */
@Service
@Slf4j
public class AdminUserFacadeImpl implements AdminUserFacade {

    @Resource
    private TokenManager tokenManager;

    @Resource
    private AdminUserService adminUserService;

    public static void main(String[] args) {
        System.out.println(DigestUtils.md5DigestAsHex("CFDL13967123456".getBytes()));
    }

    @Override
    public Result<LoginBackBO> login(String emplNo, String password) {
        log.info("进入用户登录接口:emplNo:{}", emplNo);
        AdminUser user = adminUserService.getUserByEmplNo(emplNo);
        if (user == null) {
            return Result.buildErrorResult("用户不存在");
        }
        password = DigestUtils.md5DigestAsHex((emplNo + password).getBytes());
        if (!password.equals(user.getPassword())) {
            return Result.buildErrorResult("密码不正确");
        }
        AdminSessionDTO sessionDTO = new AdminSessionDTO();
        sessionDTO.setAdminId(user.getAdminUserId());
        sessionDTO.setAdminName(user.getAdminName());
        sessionDTO.setIsSuper(user.getIsSuper());
        sessionDTO.setEmplNo(emplNo);
        String token = tokenManager.buildAdminToken(sessionDTO);
        LoginBackBO result = new LoginBackBO();
        result.setToken(token);
        result.setAdminName(user.getAdminName());
        result.setIsSuper(user.getIsSuper());
        log.info("用户登录接口返回结果为:{}", JSONObject.toJSONString(result));
        return Result.buildSuccessResult(result);
    }

    @Override
    public Result logout(Long adminId) {
        adminUserService.logout(adminId);
        return Result.buildSuccessResult();
    }
}
