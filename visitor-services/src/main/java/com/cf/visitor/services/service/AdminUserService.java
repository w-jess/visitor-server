package com.cf.visitor.services.service;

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

    public AdminUser getUserByEmplNo(String emplNo) {
        AdminUser adminUser = adminUserMapper.selectByEmplNoAndState(emplNo);
        return adminUser;
    }

    public int updatePwd(String password,Long adminUserId){
        return adminUserMapper.updatePwd(password,adminUserId);
    }
}
