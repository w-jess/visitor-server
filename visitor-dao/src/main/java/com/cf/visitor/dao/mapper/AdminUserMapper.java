package com.cf.visitor.dao.mapper;

import com.cf.visitor.dao.po.AdminUser;
import org.apache.ibatis.annotations.Param;

public interface AdminUserMapper {

    AdminUser selectByEmplNoAndState(String emplNo);

    int updatePwd(@Param("password") String password,@Param("adminUserId") Long adminUserId);
}