package com.cf.uip.facade.enums;


import com.cf.support.result.ResultCode;

/**
 * 业务错误信息码表(101开始) 101 102 前三位模块  后面3位序号
 *
 * @author tasher
 * @created 2021/7/20
 */
public enum BizResultCodeEnum implements ResultCode {

    /**
     * 101 基础/其他类
     **/
    OTHER_SYSTEM_ERROR(101001, "系统开小差了，请稍后再试"),

    PARAM_NULL(101002, "参数为空"),

    PARAM_ERROR(101003, "参数有误"),

    LOCK_ERROR(101004, "系统繁忙，请稍后再试"),

    TOKEN_BUILD_ERROR(101005, "token生成失败"),


    /* 102 用户类 */
    USER_UN_EXSIT(102001, "用户不存在"),
    USER_UN_LOGIN(102002, "用户未登录"),
    WX_CODE_SESSION_ERROR(102003, "code获取session失败"),
    USER_CLOSED(102004, "用户已封禁"),

    /* 103 预约类*/
    NO_OPTIONAL_DATE(103001, "没有可选日期"),
    NO_LEFT_NUMBER_CHOICE(103002, "当前时间段人数已满或后台没有配置该时间段"),
    ALREADY_RESERVED(103003, "您当前时间段已预约过"),
    EVALUATED_ALREADY(103004, "您已经评价过一次啦"),
    CANNOT_EVALUATE_BEFORE_REVERSED_TIME(103005, "未在预约时间之后，当前无法评价"),
    CANNOT_CANCEL_BEFORE_REVERSED_TIME(103006, "预约时间之前才能取消"),
    CANNOT_ARRIVE_AFTER_RESERVE_TIME(103007, "预约时间之后无法点击已到达"),
    CANNOT_RESERVE_DATE_BEFORE(104008, "不能预约今日之前日期"),
    UNREVIEWWD_RESERVE_RECORD(104009, "预约记录未审核"),
    ALREADY_NOTICE_ADMINISTRATOR(104010, "已通知管理员"),
    NO_RESERVERECORD_EXISTED(104011, "未查询到该预约记录"),

    /* 104 后台操作类*/
    NO_RECORD(104001, "该条记录不存在"),

    TYPE_MISMATCH(104002, "类型不匹配，无法操作"),
    STATE_MISMATCH(104003, "状态不匹配，无法操作"),
    REASON_NOT_NULL(104004, "拒绝原因不能为空"),
    INVALID_OPERATION(104005, "非法操作"),

    DELETE_HAVE_RECORD(104006, "删除的配置中已有预约记录"),
    MAX_SIX_ONCE(104007, "一天最多配置6个时间段"),
    RECORD_CONFLICTS(104008, "修改配置与预约记录有冲突"),
    PERIOD_OVERLAP(104009, "新增配置时间段有重合"),

    NO_RESERVEId(104010, "ID不匹配，无法操作"),
    NO_DATE(104011, "日期不匹配，无法操作"),
    NO_TIME(104012, "开始时间或结束时间不能为空"),
    NO_NUMBER(104013, "配置人数不能为空"),
    ERROR_NUMBER(104014, "配置人数不能少于已预约人数"),
    NULL_DATE(104015, "日期不能为空");

    BizResultCodeEnum(int resultCode, String resultMsg) {
        this.code = resultCode;
        this.msg = resultMsg;
    }

    private int code;
    private String msg;

    @Override
    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    @Override
    public String getMsg() {
        return msg;
    }

    @Override
    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String formatMsg(Object... args) {
        return String.format(msg, args);
    }
}
