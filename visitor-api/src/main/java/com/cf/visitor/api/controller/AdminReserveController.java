package com.cf.visitor.api.controller;

import com.cf.support.authertication.AdminAuthenticationServer;
import com.cf.support.authertication.AdminUserAuthentication;
import com.cf.support.authertication.token.dto.AdminSessionDTO;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author weihui
 * @date 2020/10/17
 */
@AdminUserAuthentication
@RestController
@RequestMapping("/admin/reserve")
@Api(tags = "后台预约管理相关")
public class AdminReserveController {

    @Resource
    private AdminAuthenticationServer adminAuthenticationServer;

    private AdminSessionDTO getAdmin() {
        return adminAuthenticationServer.getCurrentUser();
    }

}
