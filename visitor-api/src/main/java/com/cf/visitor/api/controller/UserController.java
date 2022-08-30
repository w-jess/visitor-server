package com.cf.visitor.api.controller;


import com.cf.support.authertication.UserAuthenticationServer;
import com.cf.support.authertication.token.dto.UserSessionDTO;
import com.cf.support.result.Result;
import com.cf.support.utils.BeanConvertorUtils;
import com.cf.uip.facade.bo.UserLoginBO;
import com.cf.uip.facade.facade.UserFacade;
import com.cf.visitor.api.request.LoginByCodeReq;
import com.cf.visitor.api.response.UserLoginResp;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/user")
@Api(tags = "用户接口")
public class UserController {

    @Resource
    private UserAuthenticationServer userAuthenticationServer;

    @Resource
    private UserFacade userFacade;

    private UserSessionDTO getUser() {
        return userAuthenticationServer.getCurrentUser();
    }

    /**
     * 微信授权登录
     *
     * @param param
     * @return
     */
    @PostMapping("/loginByCode")
    public Result<UserLoginResp> loginByCode(@RequestBody LoginByCodeReq param) {
        Result<UserLoginBO> facadeResult = userFacade.loginByCode(param.getCode());
        if (!facadeResult.isSuccess()) {
            return BeanConvertorUtils.map(facadeResult, Result.class);
        }
        return Result.buildSuccessResult(BeanConvertorUtils.map(facadeResult.getData(), UserLoginResp.class));
    }

}
