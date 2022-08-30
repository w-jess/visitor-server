package com.cf.visitor.services.service;


import com.cf.visitor.dao.mapper.AdminOptLogMapper;
import com.cf.visitor.dao.po.AdminOptLog;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author weihui
 * @date 2020/10/20
 */
@Service
public class AdminOptLogService {
    @Resource
    private AdminOptLogMapper adminOptLogMapper;

    public int save(AdminOptLog item){
        return adminOptLogMapper.insertSelective(item);
    }
}
