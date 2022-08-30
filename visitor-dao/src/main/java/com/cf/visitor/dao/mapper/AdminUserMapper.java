package com.cf.visitor.dao.mapper;

import com.cf.visitor.dao.po.AdminUser;

public interface AdminUserMapper {

    AdminUser selectByEmplNoAndState(String emplNo);
}