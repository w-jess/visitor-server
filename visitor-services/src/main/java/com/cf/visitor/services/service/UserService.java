package com.cf.visitor.services.service;


import com.cf.visitor.dao.mapper.UserPOMapper;
import com.cf.visitor.dao.po.UserPO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Classname UserService
 * @Description
 * @Date 2021/8/26 13:18
 * @Created by zsz
 */
@Service
public class UserService {

    @Resource
    private UserPOMapper userPOMapper;

    /**
     * 根据openId查询用户信息
     */
    public UserPO selectByOpenId(String openId){
        return userPOMapper.selectByOpenId(openId);
    }

    /**
     * 用户信息保存
     */
    public void saveUser(UserPO userPO){
        userPOMapper.insertSelective(userPO);
    }

    /**
     * 用户信息更新
     */
    public void updateUserInfo(UserPO userPO){
        userPOMapper.updateByPrimaryKeySelective(userPO);
    }
}
