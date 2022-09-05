package com.cf.visitor.dao.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cf.visitor.dao.po.ReserveRecordPO;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface ReserveRecordMapper {

    List<ReserveRecordPO> queryTimeByDate(Date reserveDate);

    // 获取预约记录接口
    IPage<ReserveRecordPO> getCurrentUserDate(Page<?> page, @Param("item") ReserveRecordPO userId);

    // 更新state状态
    Integer updateStateByReserveRecordId(ReserveRecordPO reserveRecordPO);

    // 查询state状态
    ReserveRecordPO queryCurrentStateByReserveRecordId(ReserveRecordPO reserveRecordPO);

    // 插入数据库
    Integer insert(ReserveRecordPO reserveRecordPO);

    // 查询当天数据（一天一个用户只能申请一条）
    ReserveRecordPO queryDataByDateAndUser(ReserveRecordPO reserveRecordPO);

}
