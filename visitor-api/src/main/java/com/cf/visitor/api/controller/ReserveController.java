package com.cf.visitor.api.controller;

import com.cf.support.authertication.UserAuthentication;
import com.cf.support.authertication.UserAuthenticationServer;
import com.cf.support.authertication.token.dto.UserSessionDTO;
import com.cf.support.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author weihui
 * @date 2020/10/17
 */
@UserAuthentication
@RestController
@RequestMapping("/reserve")
@Api(tags = "小程序预约相关")
public class ReserveController {

    @Resource
    private UserAuthenticationServer userAuthenticationServer;

    private UserSessionDTO getUser() {
        return userAuthenticationServer.getCurrentUser();
    }

    @PostMapping(value = "/commit")
    @ApiOperation(value = "预约提交接口", notes = "预约提交接口")
    public Result<String> commit() {
        Long userId = getUser().getUserId();

        return null;
    }
}
