package com.cf.visitor.api.controller;

import com.cf.support.authertication.AdminAuthenticationServer;
import com.cf.support.authertication.UserAuthentication;
import com.cf.support.authertication.token.dto.AdminSessionDTO;
import io.swagger.annotations.Api;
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
    private AdminAuthenticationServer adminAuthenticationServer;

    private AdminSessionDTO getAdmin() {
        return adminAuthenticationServer.getCurrentUser();
    }

}
