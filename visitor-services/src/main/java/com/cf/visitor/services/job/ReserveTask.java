package com.cf.visitor.services.job;

import com.cf.support.utils.DingAlarmUtils;
import com.cf.visitor.services.integration.DingFacadeClient;
import com.cf.visitor.services.service.AdminReserveService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.UUID;


@Slf4j
@Component
@EnableScheduling   // 1.开启定时任务
@EnableAsync        // 2.开启多线程
public class ReserveTask {
    @Value("${spring.profiles.active}")
    private String profiles;

    @Resource
    private AdminReserveService adminReserveService;

    /**
     * 每天凌晨3点创建钉钉日程
     */
    @Async
//    @Scheduled(cron = "0 0/1 * * * ? ") //间隔1分钟
    @Scheduled(cron = "0 0 3 * * ? ") //每天凌晨3点
    public void createCalendars() {
        try {
            String traceId = UUID.randomUUID().toString().replaceAll("-", "").toUpperCase();
            MDC.put(traceId, traceId);
            if (!"prod".equals(profiles)) {
                return;
            }
            long tm = System.currentTimeMillis();
            log.info("ReserveTaskStart");
            adminReserveService.createCalendars();
            log.info("ReserveTaskEnd,rt={}", (System.currentTimeMillis() - tm));
        } catch (Exception e) {
            log.error("ReserveTaskErr", e);
            DingAlarmUtils.alarmException("ReserveTaskErr" + e.getMessage());
        } finally {
            MDC.clear();
        }
    }


    /**
     * 每天17点通知导出excel
     */
    @Async
//    @Scheduled(cron = "0 0/1 * * * ? ") //间隔1分钟
    @Scheduled(cron = "0 0 17 * * ? ") //每天17点
    public void dingtalkExport() {
        try {
            String traceId = UUID.randomUUID().toString().replaceAll("-", "").toUpperCase();
            MDC.put(traceId, traceId);
            if ("test".equals(profiles)) {
                long tm = System.currentTimeMillis();
                log.info("dingtalkExportStart");
                DingFacadeClient.reservePush("【CFMOTO机车文化展厅】请点击查看次日接待详情 https://192.168.1.116/#/audit/index");
                log.info("dingtalkExportEnd,rt={}", (System.currentTimeMillis() - tm));
            } else if ("prod".equals(profiles)) {
                long tm = System.currentTimeMillis();
                log.info("dingtalkExportStart");
                //TODO 生产环境链接
                DingFacadeClient.reservePush("【CFMOTO机车文化展厅】请点击查看次日接待详情");
                log.info("dingtalkExportEnd,rt={}", (System.currentTimeMillis() - tm));
            } else {
                return;
            }
        } catch (Exception e) {
            log.error("dingtalkExportErr", e);
            DingAlarmUtils.alarmException("dingtalkExportErr" + e.getMessage());
        } finally {
            MDC.clear();
        }
    }
}