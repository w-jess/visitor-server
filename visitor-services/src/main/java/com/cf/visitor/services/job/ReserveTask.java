package com.cf.visitor.services.job;

import com.cf.support.utils.DingAlarmUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 预约定时任务创建钉钉日程
 */
@Slf4j
@Component
@EnableScheduling   // 1.开启定时任务
@EnableAsync        // 2.开启多线程
public class ReserveTask {
    @Value("${spring.profiles.active}")
    private String profiles;


    @Async
//    @Scheduled(cron = "0 0/1 * * * ? ") //间隔1分钟
    @Scheduled(cron = "0 0 3 * * ? ") //每天凌晨3点
    public void createCalendars() {
        try {
            String traceId = UUID.randomUUID().toString().replaceAll("-", "").toUpperCase();
            MDC.put(traceId, traceId);
            if(!"prod".equals(profiles)){
                return;
            }
            long tm = System.currentTimeMillis();
            log.info("ReserveTaskStart");

            log.info("ReserveTaskEnd,rt={}", (System.currentTimeMillis() - tm));
        } catch (Exception e) {
            log.error("ReserveTaskErr", e);
            DingAlarmUtils.alarmException("ReserveTaskErr" + e.getMessage());
        }finally {
            MDC.clear();
        }
    }
}