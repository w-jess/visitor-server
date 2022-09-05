package com.cf.visitor.dao.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cf.visitor.dao.po.ReserveRecordPO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ReserveRecordPOMapper {

    int updateByPrimaryKeySelective(ReserveRecordPO record);

    IPage<ReserveRecordPO> getReserveRecords(Page<?> page, @Param("item") ReserveRecordPO record);

    ReserveRecordPO selectByPrimaryKey(Long reserveRecordId);

    List<ReserveRecordPO> selectALL();
}