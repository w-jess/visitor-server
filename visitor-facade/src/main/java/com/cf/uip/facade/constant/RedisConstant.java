package com.cf.uip.facade.constant;

/**
 * @author weihui
 * @date 2020/10/16
 */
public interface RedisConstant {

    //用户登录锁
    String USER_LOGIN_LOCK_KEY = "automat:user:login:lock:";
    int USER_LOGIN_LOCK_KEY_WAIT = 0;
    int USER_LOGIN_LOCK_KEY_EXPIRE = 5;

    //定时任务锁
    String RESERVE_TASK_LOCK_KEY = "automat:reserve:task:lock:";
    int RESERVE_TASK_LOCK_KEY_WAIT = 0;
    int RESERVE_TASK_LOCK_KEY_EXPIRE = 5;

}
