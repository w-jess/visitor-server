package com.cf.visitor.api.controller;

import com.cf.support.authertication.UserAuthentication;
import com.cf.support.authertication.UserAuthenticationServer;
import com.cf.support.authertication.token.dto.UserSessionDTO;
import com.cf.support.result.PageResponse;
import com.cf.support.result.Result;
import com.cf.support.utils.BeanConvertorUtils;
import com.cf.support.utils.PhoneCheckUtil;
import com.cf.uip.facade.bo.ReserveRecordBO;
import com.cf.uip.facade.bo.ReserveValidDateBO;
import com.cf.uip.facade.dto.ReserveEvaluateDTO;
import com.cf.uip.facade.dto.ReserveRecordDTO;
import com.cf.uip.facade.enums.BizResultCodeEnum;
import com.cf.uip.facade.enums.TypeEnum;
import com.cf.visitor.api.request.ReserveEvaluateReq;
import com.cf.visitor.api.request.ReserveRecordReq;
import com.cf.visitor.api.request.ReserveReq;
import com.cf.visitor.api.response.ReserveRecordResp;
import com.cf.visitor.api.response.ReserveValidDateResp;
import com.cf.visitor.services.service.ReserveRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.regex.Pattern;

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
    public Result commit(@RequestBody ReserveRecordReq param) {
        //联系方式, 人数只能输入数字, 这里联系方式为空也不会报错，因为不同类型不一样
        Pattern regPattern = Pattern.compile("[0-9]*");
        if ((param.getTel() != null && !regPattern.matcher(param.getTel()).matches()) || !regPattern.matcher(Strings.isBlank(param.getRecNumber() == null ? "" : param.getRecNumber().toString()) ? "1" : param.getRecNumber().toString()).matches()) {
            return Result.buildResult(BizResultCodeEnum.PARAM_ERROR);
        }

        if (StringUtils.isBlank(param.getReserveTime()) || StringUtils.isBlank(param.getReserveDate().toString()) || param.getRecNumber() == null || param.getRecNumber() <= 0 || param.getType() > 6 || param.getType() <= 0 || !PhoneCheckUtil.isPhoneLegal(Strings.isBlank(param.getTel()) ? param.getDepTel() : param.getTel())) {
            /**
             * 先判断传入的时间,人数是否为空，为空直接返回，校验失败,type 是否合法
             */
            return Result.buildResult(BizResultCodeEnum.PARAM_ERROR);
        }
        int type = param.getType();
        // 1.个人
        if (type == TypeEnum.TYPE_PERSONAL.getCode()) {
            // 访客姓名，联系方式，性别，身份证号，参观日期，参观时间,
            Pattern singleIdNoReg = Pattern.compile("^[1-9]\\d{5}(18|19|([23]\\d))\\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$");
            if (StringUtils.isBlank(param.getName()) || StringUtils.isBlank(param.getTel()) || param.getIdNo().length() != 18 || StringUtils.isBlank(String.valueOf(param.getSex())) || param.getName().length() > 20 || (param.getSex() != 2 && param.getSex() != 1) || param.getRecNumber() != 1 || !singleIdNoReg.matcher(param.getIdNo()).matches()) {
                // 参数校验 失败
                return Result.buildResult(BizResultCodeEnum.PARAM_ERROR);
            }
        }

        // 不是个人的时候进行字段长度合法性校验
        if (param.getType() != 1) {
            // 统一判断对接人姓名长度,描述长度
            if ((StringUtils.isNotBlank(param.getDepName()) && param.getDepName().length() > 20) || StringUtils.isBlank(String.valueOf(param.getRecDesc())) || (param.getRecDesc() != null && param.getRecDesc().length() > 100) || (param.getRecBusiness() != null && param.getRecBusiness().length() > 50) || (param.getDepartment() != null && param.getDepartment().length() > 20) || (param.getName() != null && param.getName().length() > 20) || (param.getSpecialReq() != null && param.getSpecialReq().length() > 100) || (param.getRecWelcome() != null && param.getRecWelcome().length() > 50) || (param.getRecNumber() != null && param.getRecNumber() > 10000) || (param.getDepTel() != null && !regPattern.matcher(param.getDepTel()).matches())) {
                return Result.buildResult(BizResultCodeEnum.PARAM_ERROR);
            }
        }

        // 2.工业旅游
        if (type == TypeEnum.TYPE_INDUSTRIAL_TOURISM.getCode()) {
            // 对接人姓名，对接人电话，参观时间，人数，描述
            // 需求更改： 对接人改成来访者
            if (StringUtils.isBlank(param.getTel()) || StringUtils.isBlank(param.getRecDesc())) {
                return Result.buildResult(BizResultCodeEnum.PARAM_ERROR);
            }
        }
        // 3. 业务来访
        if (type == TypeEnum.TYPE_BUSINESS_VISIT.getCode() || type == TypeEnum.TYPE_GOVERNMENT_VISIT.getCode()) {
            // 来访者姓名，单位，讲解需求，描述， 对接人部门、姓名、电话，
            // 来访者姓名， 来访者单位， 讲解需求， 描述， 对接人部门， 对接人姓名， 对接人电话
            if (StringUtils.isBlank(param.getRecBusiness()) || StringUtils.isBlank(param.getDepartment()) || StringUtils.isBlank(param.getDepTel()) || StringUtils.isBlank(param.getName())) {
                return Result.buildResult(BizResultCodeEnum.PARAM_ERROR);
            }
        }
        // 4.参观交流
        if (type == TypeEnum.TYPE_VISIT_AND_COMMUNICATION.getCode()) {
            // 来访者单位、对接人姓名，对接人电话， 描述
            if (StringUtils.isBlank(param.getRecBusiness()) || StringUtils.isBlank(param.getTel())) {
                return Result.buildResult(BizResultCodeEnum.PARAM_ERROR);
            }
        }
        // 6.其他
        if (type == TypeEnum.TYPE_OTHER.getCode()) {
            // 对接人姓名、电话，描述
            if (StringUtils.isBlank(param.getTel())) {
                return Result.buildResult(BizResultCodeEnum.PARAM_ERROR);
            }
        }

        // 获取当前登录用户id
        param.setUserId(getUser().getUserId());
        ReserveRecordDTO reserveRecordDTO = new ReserveRecordDTO();
        BeanConvertorUtils.copy(param, reserveRecordDTO);
        return reserveRecordService.saveToReserveRecord(reserveRecordDTO);
    }

    @PostMapping(value = "/select/date")
    @ApiOperation(value = "个人获取可选日期接口", notes = "个人获取可选日期接口")
    public Result<List<ReserveValidDateResp>> getValidDate() {
        /**
         * 在获取日期的时候就要进行可选择时间的判断，如果这个日期没有可选时间，返回错误
         */
        List<ReserveValidDateBO> validDate = reserveRecordService.getValidDate();
        if (validDate.isEmpty()) {
            return Result.buildResult(BizResultCodeEnum.NO_OPTIONAL_DATE);
        }
        List<ReserveValidDateResp> reserveValidDateResps = BeanConvertorUtils.copyList(validDate, ReserveValidDateResp.class);
        return Result.buildSuccessResult(reserveValidDateResps);
    }

    @PostMapping(value = "/records")
    @ApiOperation(value = "获取预约记录", notes = "获取预约记录")
    public Result<PageResponse<ReserveRecordResp>> getReserveRecords(@RequestBody ReserveReq param) {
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
    public Result arrive(@RequestBody ReserveReq param) {
        return reserveRecordService.arrive(param.getReserveRecordId());
    }

    @PostMapping(value = "/cancel")
    @ApiOperation(value = "访客取消接口", notes = "访客取消接口")
    public Result cancel(@RequestBody ReserveReq param) {
        return reserveRecordService.cancel(param.getReserveRecordId());
    }


    @PostMapping(value = "/evaluate")
    @ApiOperation(value = "访客评价接口", notes = "访客评价接口")
    public Result evaluate(@RequestBody ReserveEvaluateReq param) {
        // 评价字数判断
        if (param.getEvaluateDesc().length() > 255) {
            return Result.buildResult(BizResultCodeEnum.PARAM_ERROR);
        }
        param.setUserId(getUser().getUserId());
        ReserveEvaluateDTO reserveEvaluateDTO = new ReserveEvaluateDTO();
        BeanConvertorUtils.copy(param, reserveEvaluateDTO);
        return reserveRecordService.evaluate(reserveEvaluateDTO);
    }

    @PostMapping(value = "/detail")
    @ApiOperation(value = "获取预约记录详情", notes = "获取预约记录详情")
    public Result<ReserveRecordResp> getDetail(@RequestBody ReserveReq param) {
        if (param.getReserveRecordId() == 0) {
            return Result.buildErrorResult("id不能为空");
        }
        Result<ReserveRecordBO> detail = reserveRecordService.getDetail(param.getReserveRecordId());
        if (!getUser().getUserId().equals(detail.getData().getUserId())) {
            return Result.buildErrorResult("预约记录详情获取失败,只能本人查看");
        }
        /**
         * 防止拷贝报错
         */
        if (detail.isSuccess() && null != detail.getData()) {
            return Result.buildSuccessResult(BeanConvertorUtils.map(detail.getData(), ReserveRecordResp.class));
        }
        return BeanConvertorUtils.map(detail, Result.class);
    }
}
