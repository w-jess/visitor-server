package com.cf.visitor.services.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 短信 配置
 */
@Component
@ConfigurationProperties(prefix = "sms")
@Data
public class SmsProperties {

    private String account;
    private String password;
    private String extno;

}
