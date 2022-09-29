package com.cf.uip.facade.constant;

/**
 * @author weihui
 * @date 2020/10/16
 */
public interface RedisConstant {

    //用户登录锁
    String USER_LOGIN_LOCK_KEY = "visitor:user:login:lock:";
    int USER_LOGIN_LOCK_KEY_WAIT = 0;
    int USER_LOGIN_LOCK_KEY_EXPIRE = 5;


    //定时任务-创建日程锁
    String JOB_CALENDARS_LOCK_KEY = "visitor:job:calendars:lock";
    int JOB_CALENDARS_LOCK_KEY_WAIT = 0;
    int JOB_CALENDARS_LOCK_KEY_EXPIRE = 5;

    //定时任务-导出数据锁
    String JOB_EXPORT_LOCK_KEY = "visitor:job:export:lock";
    int JOB_EXPORT_LOCK_KEY_WAIT = 0;
    int JOB_EXPORT_LOCK_KEY_EXPIRE = 5;
}
