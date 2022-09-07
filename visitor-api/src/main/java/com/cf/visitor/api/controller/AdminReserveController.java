package com.cf.visitor.api.controller;

import com.cf.support.authertication.AdminUserAuthentication;
import com.cf.support.result.PageRequest;
import com.cf.support.result.PageResponse;
import com.cf.support.result.Result;
import com.cf.support.utils.BeanConvertorUtils;
import com.cf.uip.facade.bo.ReserveRecordBO;
import com.cf.uip.facade.bo.ReserveRuleConfigBO;
import com.cf.uip.facade.bo.ReserveRuleDateBO;
import com.cf.uip.facade.dto.*;
import com.cf.visitor.api.annotation.AdminOptLogTitle;
import com.cf.visitor.api.request.*;
import com.cf.visitor.api.response.ReserveRecordResp;
import com.cf.visitor.api.response.ReserveRuleConfigResp;
import com.cf.visitor.api.response.ReserveRuleDateResp;
import com.cf.visitor.services.service.AdminReserveService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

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
    private AdminReserveService adminReserveService;

    @AdminOptLogTitle("获取预约记录分页接口")
    @PostMapping(value = "/record")
    @ApiOperation(value = "获取预约记录分页接口", notes = "获取预约记录分页接口")
    public Result<PageResponse<ReserveRecordResp>> pageRecord(@RequestBody ReserveRecReq param) {
        ReserveRecDTO dto = new ReserveRecDTO();
        BeanConvertorUtils.copy(param, dto);
        PageResponse<ReserveRecordBO> result = adminReserveService.pageRecord(dto);
        List<ReserveRecordResp> reserveRecordResp = BeanConvertorUtils.copyList(result.getList(), ReserveRecordResp.class);
        return Result.buildSuccessResult(new PageResponse(reserveRecordResp, result.getPageNo(), result.getTotal(), result.getPageSize()));
    }

    @AdminOptLogTitle("获取预约记录详情接口")
    @PostMapping(value = "/detail")
    @ApiOperation(value = "获取预约记录详情接口", notes = "获取预约记录详情接口")
    public Result<ReserveRecordResp> detailRecord(@RequestBody Long reserveRecordId) {
        ReserveRecordBO result = adminReserveService.detailRecord(reserveRecordId);
        ReserveRecordResp recordResp = new ReserveRecordResp();
        BeanConvertorUtils.copy(result, recordResp);
        return Result.buildSuccessResult(recordResp);
    }

    @AdminOptLogTitle("预约操作接口")
    @PostMapping(value = "/opt")
    @ApiOperation(value = "预约操作接口", notes = "预约操作接口")
    public Result optRecord(@RequestBody ReserveOptReq param) {
        ReserveOptDTO ro = new ReserveOptDTO();
        BeanConvertorUtils.copy(param,ro);
        return adminReserveService.optRecord(ro);
    }

    @AdminOptLogTitle("获取配置记录分页接口")
    @PostMapping(value = "/config/page")
    @ApiOperation(value = "获取配置记录分页接口", notes = "获取配置记录分页接口")
    public Result<PageResponse<ReserveRuleConfigResp>> pageConfig(@RequestBody PageRequest param) {
        PageResponse<ReserveRuleConfigBO> result = adminReserveService.pageConfig(param.getPageNo(), param.getPageSize());
        List<ReserveRuleConfigResp> reserveRuleConfigResp = BeanConvertorUtils.copyList(result.getList(), ReserveRuleConfigResp.class);
        return Result.buildSuccessResult(new PageResponse(reserveRuleConfigResp, result.getPageNo(), result.getTotal(), result.getPageSize()));
    }

    @AdminOptLogTitle(" 获取配置记录明细接口")
    @PostMapping(value = "/config/item")
    @ApiOperation(value = " 获取配置记录明细接口", notes = " 获取配置记录明细接口")
    public Result<List<ReserveRuleDateResp>> itemConfig(@RequestBody(required = false) Date ruleDate) {
        if (ruleDate == null) {
            return Result.buildErrorResult("请选择日期后进行查询");
        }
        List<ReserveRuleDateBO> result = adminReserveService.itemConfig(ruleDate);
        List<ReserveRuleDateResp> ReserveRuleDateResp = BeanConvertorUtils.copyList(result, ReserveRuleDateResp.class);
        return Result.buildSuccessResult(ReserveRuleDateResp);
    }

    @AdminOptLogTitle("删除配置确认接口")
    @PostMapping(value = "/config/check")
    @ApiOperation(value = "删除配置确认接口", notes = "删除配置确认接口")
    public Result checkConfig(@RequestBody Long reserveRuleConfigId) {
        return adminReserveService.checkConfig(reserveRuleConfigId);
    }

    @AdminOptLogTitle("保存配置接口")
    @PostMapping(value = "/config/save")
    @ApiOperation(value = "保存配置接口", notes = "保存配置接口")
    public Result saveConfig(@RequestBody ReserveRuleSaveReq param) {
        List<ReserveRuleAddDTO> listDTO = BeanConvertorUtils.copyList(param.getSaveList(), ReserveRuleAddDTO.class);
        return adminReserveService.saveConfig(param.getRuleDate(), listDTO);
    }
}
