package com.cf.visitor.api.controller;

import com.cf.support.authertication.AdminUserAuthentication;
import com.cf.support.result.Result;
import com.cf.visitor.api.annotation.AdminOptLogTitle;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author weihui
 * @date 2020/10/17
 */
@AdminUserAuthentication
@RestController
@RequestMapping("/admin/reserve")
@Api(tags = "后台预约管理相关")
public class AdminReserveController {

    @AdminOptLogTitle("新增预约配置规则")
    @PostMapping(value = "/config/add")
    @ApiOperation(value = "新增预约配置规则", notes = "新增预约配置规则")
    public Result<String> addConfig() {

        return null;
    }
}
