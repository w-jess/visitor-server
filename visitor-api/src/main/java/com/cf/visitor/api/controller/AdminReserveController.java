package com.cf.visitor.api.controller;

import com.cf.support.authertication.AdminUserAuthentication;
import com.cf.support.result.PageRequest;
import com.cf.support.result.PageResponse;
import com.cf.support.result.Result;
import com.cf.support.utils.BeanConvertorUtils;
import com.cf.support.utils.ExcelUtiles;
import com.cf.uip.facade.bo.ReserveRecordBO;
import com.cf.uip.facade.bo.ReserveRuleConfigBO;
import com.cf.uip.facade.bo.ReserveRuleDateBO;
import com.cf.uip.facade.dto.ReserveOptDTO;
import com.cf.uip.facade.dto.ReserveRecDTO;
import com.cf.uip.facade.dto.ReserveRecordDTO;
import com.cf.uip.facade.dto.ReserveRuleAddDTO;
import com.cf.uip.facade.enums.BizResultCodeEnum;
import com.cf.uip.facade.enums.TypeEnum;
import com.cf.visitor.api.annotation.AdminOptLogTitle;
import com.cf.visitor.api.request.ReserveOptReq;
import com.cf.visitor.api.request.ReserveRecReq;
import com.cf.visitor.api.request.ReserveRecordReq;
import com.cf.visitor.api.request.ReserveRuleSaveReq;
import com.cf.visitor.api.response.ExportReserveRecordResp;
import com.cf.visitor.api.response.ReserveRecordResp;
import com.cf.visitor.api.response.ReserveRuleConfigResp;
import com.cf.visitor.api.response.ReserveRuleDateResp;
import com.cf.visitor.services.service.AdminReserveService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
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

    @PostMapping(value = "/record")
    @ApiOperation(value = "获取预约记录分页接口", notes = "获取预约记录分页接口")
    public Result<PageResponse<ReserveRecordResp>> pageRecord(@RequestBody ReserveRecReq param) {
        ReserveRecDTO dto = new ReserveRecDTO();
        BeanConvertorUtils.copy(param, dto);
        Integer type = dto.getType();
        Integer state = dto.getState();
        //类型校验
        if (type != null && !adminReserveService.isInType(type)) {
            return Result.buildErrorResult(BizResultCodeEnum.TYPE_MISMATCH.getMsg());
        }
        //状态校验
        if (state != null && !adminReserveService.isInState(state)) {
            return Result.buildErrorResult(BizResultCodeEnum.STATE_MISMATCH.getMsg());
        }
        PageResponse<ReserveRecordBO> result = adminReserveService.pageRecord(dto);
        List<ReserveRecordResp> reserveRecordResp = BeanConvertorUtils.copyList(result.getList(), ReserveRecordResp.class);
        return Result.buildSuccessResult(new PageResponse(reserveRecordResp, result.getPageNo(), result.getTotal(), result.getPageSize()));
    }

    @PostMapping(value = "/exportReserveList")
    @ApiOperation(value = "导出预约记录接口", notes = "导出预约记录接口")
    public void exportReserveList(@RequestBody ReserveRecReq param, HttpServletResponse response) {
        ReserveRecDTO dto = new ReserveRecDTO();
        BeanConvertorUtils.copy(param, dto);
        List<ReserveRecordBO> result = adminReserveService.exportReserveList(dto);
        List<ExportReserveRecordResp> list = new ArrayList<>();
        for (ReserveRecordBO item : result) {
            ExportReserveRecordResp exportItem = new ExportReserveRecordResp();
            exportItem.setType(TypeEnum.getName(item.getType()));

            exportItem.setRecTime(DateFormatUtils.format(item.getReserveDate(), "yyyy-MM-dd") + " " + item.getReserveTime());
            exportItem.setRecNumber(item.getRecNumber());
            exportItem.setRecBusiness(item.getRecBusiness());

            //导出数据 来访者姓名/联系人姓名
            String name = item.getName();
            String depName = item.getDepName();
            if (StringUtils.isNotBlank(name) && StringUtils.isNotBlank(depName)) {
                name = name + "/" + depName;
            }
            if (StringUtils.isBlank(name)) {
                name = depName;
            }
            exportItem.setName(name);

            //导出数据 手机号/联系人电话
            String tel = item.getTel();
            if (StringUtils.isBlank(tel)) {
                tel = item.getDepTel();
            }
            exportItem.setTel(tel);

            list.add(exportItem);
        }
        ExcelUtiles.exportExcel(list, "预约记录", "预约记录", ExportReserveRecordResp.class, "预约记录.xls", response);
    }

    @PostMapping(value = "/detail")
    @ApiOperation(value = "获取预约记录详情接口", notes = "获取预约记录详情接口")
    public Result<ReserveRecordResp> detailRecord(@RequestBody(required = false) Long reserveRecordId) {
        if (reserveRecordId == null) {
            return Result.buildErrorResult(BizResultCodeEnum.NO_RESERVEId.getMsg());
        }
        ReserveRecordBO result = adminReserveService.detailRecord(reserveRecordId);
        if (result == null) {
            return Result.buildErrorResult(BizResultCodeEnum.NO_RECORD.getMsg());
        }
        ReserveRecordResp recordResp = new ReserveRecordResp();
        BeanConvertorUtils.copy(result, recordResp);
        return Result.buildSuccessResult(recordResp);
    }

    @AdminOptLogTitle("编辑通过接口")
    @PostMapping(value = "/edit")
    @ApiOperation(value = "编辑通过接口", notes = "编辑通过接口")
    public Result editRecord(@RequestBody ReserveRecordReq param) {
        ReserveRecordDTO reserveRecordDTO = new ReserveRecordDTO();
        BeanConvertorUtils.copy(param, reserveRecordDTO);
        return adminReserveService.editRecord(reserveRecordDTO);
    }

    @AdminOptLogTitle("预约操作接口")
    @PostMapping(value = "/opt")
    @ApiOperation(value = "预约操作接口", notes = "预约操作接口")
    public Result optRecord(@RequestBody ReserveOptReq param) {
        ReserveOptDTO reserveOptDTO = new ReserveOptDTO();
        BeanConvertorUtils.copy(param, reserveOptDTO);
        return adminReserveService.optRecord(reserveOptDTO);
    }

    @PostMapping(value = "/config/page")
    @ApiOperation(value = "获取配置记录分页接口", notes = "获取配置记录分页接口")
    public Result<PageResponse<ReserveRuleConfigResp>> pageConfig(@RequestBody PageRequest param) {
        PageResponse<ReserveRuleConfigBO> result = adminReserveService.pageConfig(param.getPageNo(), param.getPageSize());
        List<ReserveRuleConfigResp> reserveRuleConfigResp = BeanConvertorUtils.copyList(result.getList(), ReserveRuleConfigResp.class);
        return Result.buildSuccessResult(new PageResponse(reserveRuleConfigResp, result.getPageNo(), result.getTotal(), result.getPageSize()));
    }

    @PostMapping(value = "/config/item")
    @ApiOperation(value = " 获取配置记录明细接口", notes = " 获取配置记录明细接口")
    public Result<List<ReserveRuleDateResp>> itemConfig(@RequestBody(required = false) Date ruleDate) {
        if (ruleDate == null) {
            return Result.buildErrorResult(BizResultCodeEnum.NULL_DATE.getMsg());
        }
        List<ReserveRuleDateBO> result = adminReserveService.itemConfig(ruleDate);
        List<ReserveRuleDateResp> ReserveRuleDateResp = BeanConvertorUtils.copyList(result, ReserveRuleDateResp.class);
        return Result.buildSuccessResult(ReserveRuleDateResp);
    }

    @PostMapping(value = "/config/check")
    @ApiOperation(value = "删除配置确认接口", notes = "删除配置确认接口")
    public Result checkConfig(@RequestBody(required = false) Long reserveRuleConfigId) {
        if (reserveRuleConfigId == null) {
            return Result.buildErrorResult(BizResultCodeEnum.NO_RESERVEId.getMsg());
        }
        return adminReserveService.checkConfig(reserveRuleConfigId);
    }

    @AdminOptLogTitle("保存配置接口")
    @PostMapping(value = "/config/save")
    @ApiOperation(value = "保存配置接口", notes = "保存配置接口")
    public Result saveConfig(@RequestBody ReserveRuleSaveReq param) {
        List<ReserveRuleAddDTO> saveList = BeanConvertorUtils.copyList(param.getSaveList(), ReserveRuleAddDTO.class);
        return adminReserveService.saveConfig(param.getRuleDate(), saveList);
    }
}
