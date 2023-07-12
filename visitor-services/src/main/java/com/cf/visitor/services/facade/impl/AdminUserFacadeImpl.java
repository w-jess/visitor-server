package com.cf.visitor.services.facade.impl;


import com.alibaba.fastjson.JSONObject;
import com.cf.support.authertication.token.TokenManager;
import com.cf.support.authertication.token.TokenRedisConstant;
import com.cf.support.authertication.token.dto.AdminSessionDTO;
import com.cf.support.result.Result;
import com.cf.support.utils.RedisUtil;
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

    @Resource
    private RedisUtil redisUtil;

    private String serverName = "visitor";


    public static void main(String[] args) {
        System.out.println(DigestUtils.md5DigestAsHex("CFDL15244123456".getBytes()));
        System.out.println(DigestUtils.md5DigestAsHex("CFDL13914123456".getBytes()));
        System.out.println(DigestUtils.md5DigestAsHex("CFDL14966123456".getBytes()));
        System.out.println(DigestUtils.md5DigestAsHex("CFDL14965123456".getBytes()));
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
        sessionDTO.setAdminId(user.getAdminUserId().toString());
        sessionDTO.setAdminName(user.getAdminName());
        sessionDTO.setIsSuper(user.getIsSuper());
        sessionDTO.setEmplNo(emplNo);
        sessionDTO.setServerName(serverName);
        String token = tokenManager.buildAdminToken(sessionDTO);
        LoginBackBO result = new LoginBackBO();
        result.setToken(token);
        result.setAdminName(user.getAdminName());
        result.setIsSuper(user.getIsSuper());
        log.info("用户登录接口返回结果为:{}", JSONObject.toJSONString(result));
        return Result.buildSuccessResult(result);
    }

    @Override
    public Result logout(String adminId) {
        String userKey = TokenRedisConstant.ADMIN_SESSION_PREFIX + adminId;
        redisUtil.del(userKey);
        return Result.buildSuccessResult();
    }

    @Override
    public Result updatePwd(String emplNo, String oldPassword, String newPassword) {
        AdminUser user = adminUserService.getUserByEmplNo(emplNo);
        oldPassword = DigestUtils.md5DigestAsHex((emplNo + oldPassword).getBytes());
        if (!oldPassword.equals(user.getPassword())) {
            return Result.buildErrorResult("原密码不正确");
        }
        String password = DigestUtils.md5DigestAsHex((emplNo + newPassword).getBytes());
        adminUserService.updatePwd(password, user.getAdminUserId());
        String userKey = TokenRedisConstant.ADMIN_SESSION_PREFIX + user.getAdminUserId();
        redisUtil.del(userKey);
        return Result.buildSuccessResult();
    }
}
