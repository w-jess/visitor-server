package com.cf.visitor.dao.mapper;


import com.cf.visitor.dao.po.EcuPO;

public interface EcuPOMapper {
    int deleteByPrimaryKey(Long vinEcuId);

    int insert(EcuPO record);

    int insertSelective(EcuPO record);

    EcuPO selectByPrimaryKey(Long vinEcuId);

    int updateByPrimaryKeySelective(EcuPO record);

    int updateByPrimaryKey(EcuPO record);
}