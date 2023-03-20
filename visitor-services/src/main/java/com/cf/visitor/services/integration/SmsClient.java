package com.cf.visitor.services.integration;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.cf.support.result.Result;
import com.cf.support.utils.DingAlarmUtils;
import com.cf.support.utils.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;

/**
 * @author: lpy
 * @Date: 2023/03/20
 */
@Slf4j
@Service
public class SmsClient {

    private static String App = "/sms";

    private static String SMS_URL = "/sms";

    @Value("${gateway.cfmotoAppKey.sms}")
    private String cfmotoAppKey;

    @Value("${gateway.url}")
    private String url;

    public Result sendSms(String extno, String account, String password, String mobile, String content) {
        JSONObject querys = new JSONObject();
        querys.put("action", "send");
        querys.put("rt", "json");
        querys.put("account", account);
        querys.put("password", password);
        querys.put("mobile", mobile);
        querys.put("extno", extno);
        querys.put("content", content);

        HashMap<String, String> header = new HashMap<>();
        header.put("cfmotoAppKey", cfmotoAppKey);
        header.put("Accept", "*/*");

        try {
            log.info("sendSms,param={}", JSON.toJSON(querys));
            String result = HttpClientUtil.post(url + App + SMS_URL, querys, header);
            log.info("sendSms,result={}", result);
            JSONObject jsonObject = JSONObject.parseObject(result);
            return "0".equals(jsonObject.getString("status")) && jsonObject.getInteger("balance") > 0 ? Result.buildSuccessResult() : Result.buildErrorResult("短信发送异常" + result);
        } catch (Exception e) {
            log.error("sendSMSErr", e);
            DingAlarmUtils.alarmException("VisitorSendSmsErr:" + e.getMessage());
            return Result.buildErrorResult("短信发送异常" + e.getMessage());
        }
    }
}
