package com.cf.uip.facade.enums;


import com.cf.support.result.ResultCode;

/**
 * 业务错误信息码表(101开始) 100 101 前三位应用服务  后面3位序号
 *
 * @author tasher
 * @created 2021/7/20
 */
public enum BizResultCodeEnum implements ResultCode {

    /**
     * 100 基础/其他类
     **/
    OTHER_SYSTEM_ERROR(101001, "系统开小差了，请稍后再试"),

    PARAM_NULL(101002, "参数为空"),

    PARAM_ERROR(101003, "参数有误"),

    LOCK_ERROR(101004, "系统繁忙，请稍后再试"),

    TOKEN_BUILD_ERROR(101005, "token生成失败"),


    /* 101 用户类 */
    USER_UN_EXSIT(102001, "用户不存在"),
    USER_UN_LOGIN(102002, "用户未登录"),
    WX_CODE_SESSION_ERROR(102003, "code获取session失败"),
    USER_CLOSED(102004, "用户已封禁"),

    /* 103 业务类*/
    NO_OPTIONAL_DATE(103001, "没有可选日期"),

    NO_LEFT_NUMBER_CHOICE(103002, "当前时间段人数已满"),

    ALREADY_RESERVED(103003, "您已预约过"),

    ID_CANNOT_BE_NULL(104004, "id不能为空"),

    ;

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
