package com.cf.visitor.dao.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cf.visitor.dao.po.ReserveRecordPO;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface ReserveRecordPOMapper {

    int updateByPrimaryKeySelective(ReserveRecordPO record);

    IPage<ReserveRecordPO> getReserveRecords(Page<?> page, @Param("item") ReserveRecordPO record);

    List<ReserveRecordPO> getList(@Param("item") ReserveRecordPO record);

    ReserveRecordPO selectByPrimaryKey(Long reserveRecordId);

    List<ReserveRecordPO> queryTimeByDate(Date reserveDate);

    List<ReserveRecordPO> selectBySelective(@Param("item") ReserveRecordPO record);

    List<ReserveRecordPO> selectByDateSelective(@Param("item") ReserveRecordPO record);

    // 获取预约记录接口
    IPage<ReserveRecordPO> getCurrentUserDate(Page<?> page, @Param("item") ReserveRecordPO userId);

    // 更新state状态,reserveRecordId是记录id, state是状态(1:未审核,2:已通过,3:已拒绝,4:已取消,5:已到达,6:已评价,7.取消,8,评价)
    Integer updateStateByReserveRecordId(@Param("reserveRecordId") Long reserveRecordId, @Param("state") Integer state);

    // 查询state状态
    ReserveRecordPO queryCurrentStateByReserveRecordId(Long reserveRecordId);

    // 插入数据库
    Integer insert(ReserveRecordPO reserveRecordPO);

    // 查询当天数据（一天一个用户只能申请一条）
    ReserveRecordPO queryDataByDateAndUser(ReserveRecordPO reserveRecordPO);
}