package com.cf.visitor.services.job;

import com.cf.support.utils.DingAlarmUtils;
import com.cf.support.utils.RedissonUtil;
import com.cf.uip.facade.constant.RedisConstant;
import com.cf.visitor.services.integration.DingFacadeClient;
import com.cf.visitor.services.service.AdminReserveService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.UUID;
import java.util.concurrent.TimeUnit;


@Slf4j
@Component
@EnableScheduling   // 1.开启定时任务
@EnableAsync        // 2.开启多线程
public class ReserveTask {
    @Value("${spring.profiles.active}")
    private String profiles;

    @Resource
    private AdminReserveService adminReserveService;

    @Resource
    private RedissonUtil redissonUtil;

    /**
     * 每天凌晨3点创建钉钉日程
     */
    @Async
//    @Scheduled(cron = "0 0/1 * * * ? ") //间隔1分钟
    @Scheduled(cron = "0 0 3 * * ? ") //每天凌晨3点
    public void createCalendars() {
        //防止两台机器同时跑任务
        String lockKey = RedisConstant.JOB_CALENDARS_LOCK_KEY;
        RLock rLock = redissonUtil.getRLock(lockKey);
        try {
            if (!redissonUtil.tryLock(rLock, RedisConstant.JOB_CALENDARS_LOCK_KEY_WAIT, RedisConstant.JOB_CALENDARS_LOCK_KEY_EXPIRE, TimeUnit.MINUTES)) {
                log.info("createCalendars-repeat");
                return;
            }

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
            try {
                redissonUtil.unlock(rLock);
            } catch (Exception e) {
                log.error("解锁异常,key:[{}],e:", lockKey, e);
            }
            MDC.clear();
        }
    }


    /**
     * 每天17点通知导出excel
     */
    @Async
//    @Scheduled(cron = "0 0/1 * * * ? ") //间隔1分钟
//    @Scheduled(cron = "0 0 17 * * ? ") //每天17点
    @Scheduled(cron = "0 47 10 * * ?")
    public void dingtalkExport() {
        //防止两台机器同时跑任务
        String lockKey = RedisConstant.JOB_EXPORT_LOCK_KEY;
        RLock rLock = redissonUtil.getRLock(lockKey);
        try {
            if (!redissonUtil.tryLock(rLock, RedisConstant.JOB_EXPORT_LOCK_KEY_WAIT, RedisConstant.JOB_EXPORT_LOCK_KEY_EXPIRE, TimeUnit.MINUTES)) {
                log.info("dingtalkExport-repeat");
                return;
            }

            String traceId = UUID.randomUUID().toString().replaceAll("-", "").toUpperCase();
            MDC.put(traceId, traceId);

            String url = "https://192.168.1.116/#/audit/index";
            if ("prod".equals(profiles)) {
                url = "https://visitor.cfmoto.com/#/audit/index";
            }

            long tm = System.currentTimeMillis();
            log.info("dingtalkExportStart");
            DingFacadeClient.reservePush("【CFMOTO机车文化展厅】请点击查看次日接待详情 " + url);
            log.info("dingtalkExportEnd,rt={}", (System.currentTimeMillis() - tm));
        } catch (Exception e) {
            log.error("dingtalkExportErr", e);
            DingAlarmUtils.alarmException("dingtalkExportErr" + e.getMessage());
        } finally {
            try {
                redissonUtil.unlock(rLock);
            } catch (Exception e) {
                log.error("解锁异常,key:[{}],e:", lockKey, e);
            }
            MDC.clear();
        }
    }
}