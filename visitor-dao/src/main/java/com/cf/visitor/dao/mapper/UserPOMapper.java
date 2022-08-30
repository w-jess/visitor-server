package com.cf.visitor.dao.mapper;


import com.cf.visitor.dao.po.UserPO;

public interface UserPOMapper {

    int insertSelective(UserPO record);

    int updateByPrimaryKeySelective(UserPO record);

    UserPO selectByOpenId(String openId);
}