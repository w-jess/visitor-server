package com.cf.visitor.api.controller;

import com.cf.support.authertication.UserAuthentication;
import com.cf.support.authertication.UserAuthenticationServer;
import com.cf.support.authertication.token.dto.UserSessionDTO;
import com.cf.support.result.PageResponse;
import com.cf.support.result.Result;
import com.cf.support.utils.BeanConvertorUtils;
import com.cf.uip.facade.bo.ReserveRecordBO;
import com.cf.uip.facade.dto.ReserveEvaluateDTO;
import com.cf.uip.facade.dto.ReserveRecordDTO;
import com.cf.visitor.api.request.ReserveEvaluateReq;
import com.cf.visitor.api.request.ReserveRecordReq;
import com.cf.visitor.api.response.ReserveRecordResp;
import com.cf.visitor.services.service.ReserveRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.*;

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

    @Resource
    private ReserveRecordService reserveRecordService;

    private UserSessionDTO getUser() {
        return userAuthenticationServer.getCurrentUser();
    }

    @PostMapping(value = "/commit")
    @ApiOperation(value = "预约提交接口", notes = "预约提交接口")
    public Result<String> commit(@RequestBody ReserveRecordReq param) {
        if (StringUtils.isBlank(param.getReserveTime())||StringUtils.isBlank(param.getReserveDate().toString()) || param.getRecNumber()<=0){
            /**
             * 先判断传入的时间,人数是否为空，为空直接返回，校验失败
             */
            return null;
        }
        switch (param.getType()){
            // 1.个人
            case 1:
                // 访客姓名，联系方式，性别，身份证号，参观日期，参观时间, （联系方式可能传进来邮箱之类的）
                if(StringUtils.isBlank(param.getName()) || StringUtils.isBlank(param.getTel())|| param.getIdNo().length()!=18 || StringUtils.isBlank(String.valueOf(param.getSex()))){
                    // 参数校验 失败
                    return null;
                }
                // 处理逻辑
                break;
            // 2.工业旅游
            case 2:
                // 对接人姓名，对接人电话，参观时间，人数，描述
                if (StringUtils.isBlank(param.getDepName()) || StringUtils.isBlank(param.getDepTel()) || StringUtils.isBlank(String.valueOf(param.getRecDesc()))){
                    return null;
                }
                break;
            // 3. 业务来访
            case 3:
            case 5:
                // 来访者姓名，单位，讲解需求，描述， 对接人部门、姓名、电话，
                // 来访者姓名， 来访者单位， 讲解需求， 描述， 对接人部门， 对接人姓名， 对接人电话
                if (StringUtils.isBlank(param.getName()) || StringUtils.isBlank(param.getRecBusiness()) || StringUtils.isBlank(param.getRecDesc()) || StringUtils.isBlank(param.getDepartment()) || StringUtils.isBlank(param.getDepName()) || StringUtils.isBlank(param.getDepTel())){
                    return null;
                }
                    //
                    break;
            // 4.参观交流
            case 4:
                // 来访者单位、来访者姓名，电话， 描述
                if (StringUtils.isBlank(param.getRecBusiness()) || StringUtils.isBlank(param.getName()) || StringUtils.isBlank(param.getTel()) || StringUtils.isBlank(param.getRecDesc())) {
                    return null;
                }
                    break;
            // 6.其他
            case 6:
                // 对接人姓名、电话，描述
                if(StringUtils.isBlank(param.getDepName())|| StringUtils.isBlank(param.getDepTel())|| StringUtils.isBlank(param.getRecDesc())){
                    return null;
                }
                break;
            default:
                return Result.buildErrorResult("预约失败");
        }
        // 获取当前登录用户id
        // TODO: userid获取需要改一下
        param.setUserId(getUser().getUserId());
        ReserveRecordDTO reserveRecordDTO = new ReserveRecordDTO();
        BeanConvertorUtils.copy(param, reserveRecordDTO);
        Boolean isSuccess = reserveRecordService.saveToReserveRecord(reserveRecordDTO);
        if (isSuccess){
            return Result.buildSuccessResult("预约成功");
        }

        return Result.buildErrorResult("预约失败");
    }

    @PostMapping(value = "/select/date")
    @ApiOperation(value = "获取可选日期接口", notes = "获取可选日期接口")
    public Result<Set<Date>>  getValidDate(){
        /**
         * 在获取日期的时候就要进行可选择时间的判断，如果这个日期没有可选时间，返回错误
         */
        if (reserveRecordService.getValidDate().size()==0){
            return Result.buildErrorResult();
        }
        return Result.buildSuccessResult(reserveRecordService.getValidDate());
    }

    @PostMapping(value = "/select/time")
    @ApiOperation(value = "获取可选择时间", notes = "获取可选择时间")
    public Result<List<String>> getValidateTime(@RequestBody ReserveRecordReq param){
        ReserveRecordDTO reserveRecordDTO = new ReserveRecordDTO();
        BeanConvertorUtils.copy(param, reserveRecordDTO);
        List<String> validateTime = reserveRecordService.getValidateTime(reserveRecordDTO);
        return Result.buildSuccessResult(validateTime);
    }

    @PostMapping(value = "/records")
    @ApiOperation(value = "获取预约记录", notes = "获取预约记录")
    public Result<PageResponse<ReserveRecordResp>> getReserveRecords(@RequestBody ReserveRecordReq param){
        /**
         * 根据预约时间段来设置状态并展示
         */
        param.setUserId(getUser().getUserId());
        ReserveRecordDTO reserveRecordDTO = new ReserveRecordDTO();
        BeanConvertorUtils.copy(param, reserveRecordDTO);
        PageResponse<ReserveRecordBO> reserveRecords = reserveRecordService.getReserveRecords(reserveRecordDTO);
        List<ReserveRecordResp> reserveRecordResps = BeanConvertorUtils.copyList(reserveRecords.getList(), ReserveRecordResp.class);
        return Result.buildSuccessResult(new PageResponse<>(reserveRecordResps, reserveRecords.getPageNo(), reserveRecords.getTotal(), reserveRecords.getPageSize()));
    }

    @PostMapping(value = "/arrive")
    @ApiOperation(value = "访客已到达", notes = "访客已到达")
    public Result<String> arrive(@RequestBody ReserveRecordReq param){
        if (param.getReserveRecordId()==0){
            return Result.buildErrorResult();
        }
        if (reserveRecordService.arrive(param.getReserveRecordId())){
            return Result.buildSuccessResult();
        }
        return Result.buildErrorResult();
    }

    @PostMapping(value = "/cancel")
    @ApiOperation(value = "访客取消接口", notes = "访客取消接口")
    public Result<String> cancel(@RequestBody ReserveRecordReq param){
        if(reserveRecordService.cancel(param.getReserveRecordId())){
            return Result.buildSuccessResult();
        }
        return Result.buildErrorResult();
    }

    @PostMapping(value = "/evaluate")
    @ApiOperation(value = "访客评价接口", notes = "访客评价接口")
    public Result<String> evaluate(@RequestBody ReserveEvaluateReq param){
        if(param.getReserveRecordId()==0){
            return Result.buildErrorResult("您暂时没有待评价的记录");
        }
        param.setUserId(getUser().getUserId());
        ReserveEvaluateDTO reserveEvaluateDTO = new ReserveEvaluateDTO();
        BeanConvertorUtils.copy(param, reserveEvaluateDTO);
        if (reserveRecordService.evaluate(reserveEvaluateDTO)){
            Result.buildSuccessResult();
        }
        return Result.buildErrorResult("评价失败");
    }
}
