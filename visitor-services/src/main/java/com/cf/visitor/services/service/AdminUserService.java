package com.cf.visitor.services.service;

import com.cf.support.authertication.token.TokenRedisConstant;
import com.cf.support.utils.RedisUtil;
import com.cf.visitor.dao.mapper.AdminUserMapper;
import com.cf.visitor.dao.po.AdminUser;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author weihui
 * @date 2020/10/17
 */
@Service
public class AdminUserService {

    @Resource
    private AdminUserMapper adminUserMapper;
    @Resource
    private RedisUtil redisUtil;

    public AdminUser getUserByEmplNo(String emplNo) {
        AdminUser adminUser = adminUserMapper.selectByEmplNoAndState(emplNo);
        return adminUser;
    }

    public void logout(Long adminId) {
        String userKey = TokenRedisConstant.ADMIN_SESSION_PREFIX + adminId;
        redisUtil.del(userKey);
    }
}
