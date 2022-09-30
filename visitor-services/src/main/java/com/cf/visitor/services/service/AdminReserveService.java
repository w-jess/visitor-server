package com.cf.visitor.services.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cf.support.exception.BusinessException;
import com.cf.support.result.PageResponse;
import com.cf.support.result.Result;
import com.cf.support.utils.BeanConvertorUtils;
import com.cf.support.utils.CFDateUtils;
import com.cf.support.utils.SmsUtil;
import com.cf.uip.facade.bo.ReserveRecordBO;
import com.cf.uip.facade.bo.ReserveRuleConfigBO;
import com.cf.uip.facade.bo.ReserveRuleDateBO;
import com.cf.uip.facade.dto.ReserveOptDTO;
import com.cf.uip.facade.dto.ReserveRecDTO;
import com.cf.uip.facade.dto.ReserveRecordDTO;
import com.cf.uip.facade.dto.ReserveRuleAddDTO;
import com.cf.uip.facade.enums.BizResultCodeEnum;
import com.cf.uip.facade.enums.StateEnum;
import com.cf.uip.facade.enums.TypeEnum;
import com.cf.visitor.dao.mapper.ReserveEvaluateMapper;
import com.cf.visitor.dao.mapper.ReserveRecordPOMapper;
import com.cf.visitor.dao.mapper.ReserveRuleConfigPOMapper;
import com.cf.visitor.dao.po.ReserveEvaluatePO;
import com.cf.visitor.dao.po.ReserveRecordPO;
import com.cf.visitor.dao.po.ReserveRuleConfigPO;
import com.cf.visitor.services.integration.DingFacadeClient;
import com.cf.visitor.services.properties.SmsProperties;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

@Service
public class AdminReserveService {

    @Resource
    private ReserveRecordPOMapper reserveRecordPOMapper;

    @Resource
    private ReserveRuleConfigPOMapper reserveRuleConfigPOMapper;

    @Resource
    private ReserveEvaluateMapper reserveEvaluateMapper;

    @Autowired
    private SmsProperties sms;

    @Value("${dingCalendar.userId}")
    private String userId;

    public Boolean isInType(Integer type) {
        TypeEnum[] typeEnums = TypeEnum.values();
        for (TypeEnum typeEnum : typeEnums) {
            if (typeEnum.getCode().equals(type)) {
                return true;
            }
        }
        return false;
    }

    public Boolean isInState(Integer state) {
        StateEnum[] stateEnums = StateEnum.values();
        for (StateEnum stateEnum : stateEnums) {
            if (stateEnum.getCode().equals(state)) {
                return true;
            }
        }
        return false;
    }

    public PageResponse<ReserveRecordBO> pageRecord(ReserveRecDTO param) {
        ReserveRecordPO recordPO = new ReserveRecordPO();
        BeanConvertorUtils.copy(param, recordPO);
        Page page = new Page();
        page.setCurrent(param.getPageNo());
        page.setSize(param.getPageSize());
        IPage<ReserveRecordPO> reserveRecords = reserveRecordPOMapper.getReserveRecords(page, recordPO);
        List<ReserveRecordPO> records = reserveRecords.getRecords();
        List<ReserveRecordBO> reserveRecordBOS = BeanConvertorUtils.copyList(records, ReserveRecordBO.class);
        for (ReserveRecordBO recordBO : reserveRecordBOS) {
            recordBO.setRecTime(DateFormatUtils.format(recordBO.getReserveDate(), "yyyy-MM-dd") + " " + recordBO.getReserveTime());
        }
        return new PageResponse<>(reserveRecordBOS, param.getPageNo(), reserveRecords.getTotal(), param.getPageSize());
    }

    public List<ReserveRecordBO> exportReserveList(ReserveRecDTO param) {
        ReserveRecordPO recordPO = new ReserveRecordPO();
        BeanConvertorUtils.copy(param, recordPO);
        List<ReserveRecordPO> reserveRecords = reserveRecordPOMapper.getList(recordPO);
        return BeanConvertorUtils.copyList(reserveRecords, ReserveRecordBO.class);
    }

    public ReserveRecordBO detailRecord(Long reserveRecordId) {
        ReserveRecordPO recordPO = reserveRecordPOMapper.selectByPrimaryKey(reserveRecordId);
        if (recordPO == null) {
            return null;
        }
        ReserveRecordBO recordBO = new ReserveRecordBO();
        BeanConvertorUtils.copy(recordPO, recordBO);
        recordBO.setRecTime(DateFormatUtils.format(recordBO.getReserveDate(), "yyyy-MM-dd") + " " + recordBO.getReserveTime());
        if (recordPO.getState() == StateEnum.STATE_EVALUATED.getCode()) {
            ReserveEvaluatePO evaluatePO = reserveEvaluateMapper.queryEvaluateByReserveEvaluate(reserveRecordId);
            BeanConvertorUtils.copy(evaluatePO, recordBO);
        }
        return recordBO;
    }

    @Transactional
    public Result editRecord(ReserveRecordDTO param) {
        if (param.getState() != StateEnum.STATE_PASSED.getCode()) {
            return Result.buildErrorResult(BizResultCodeEnum.STATE_MISMATCH.getMsg());
        }
        ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
        BeanConvertorUtils.copy(param, reserveRecordPO);
        reserveRecordPO.setState(null);
        reserveRecordPOMapper.updateByPrimaryKeySelective(reserveRecordPO);
        //状态更新
        ReserveOptDTO optDTO = new ReserveOptDTO();
        BeanConvertorUtils.copy(param, optDTO);
        return optRecord(optDTO);
    }

    public Result optRecord(ReserveOptDTO param) {
        ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
        BeanConvertorUtils.copy(param, reserveRecordPO);
        Long id = reserveRecordPO.getReserveRecordId();
        ReserveRecordPO recordPO = reserveRecordPOMapper.selectByPrimaryKey(id);
        if (recordPO == null) {
            return Result.buildErrorResult(BizResultCodeEnum.NO_RECORD.getMsg());
        }
        Integer state = recordPO.getState();
        Integer optState = reserveRecordPO.getState();
        Integer type = recordPO.getType();
        String phone = recordPO.getTel();
        String content = "您好！您已预约成功，点击小程序了解详情。请按预约时间准时前往，CFMOTO期待您的到来！温馨提示：如不能按时到达请提前取消预约。(CFMOTO机车文化展厅)";
        if (type == TypeEnum.TYPE_BUSINESS_VISIT.getCode() || type == TypeEnum.TYPE_GOVERNMENT_VISIT.getCode()) {
            phone = recordPO.getDepTel();
        }
        if (optState == StateEnum.STATE_CANCELLED.getCode()) {
            //取消操作
            if (state != StateEnum.STATE_PASSED.getCode()) {
                return Result.buildErrorResult(BizResultCodeEnum.STATE_MISMATCH.getMsg());
            }
            content = "您好！非常抱歉您的申请已被取消，稍后管理员将电话与您沟通，给您带来不便敬请谅解！(CFMOTO机车文化展厅)";
        } else if (optState == StateEnum.STATE_PASSED.getCode()) {
            //通过操作
            if (type == TypeEnum.TYPE_PERSONAL.getCode() || state != StateEnum.STATE_UNREVIEWED.getCode()) {
                throw new BusinessException(BizResultCodeEnum.STATE_MISMATCH.getMsg());
            }
        } else if (optState == StateEnum.STATE_REJECTED.getCode()) {
            //拒绝操作
            if (type == TypeEnum.TYPE_PERSONAL.getCode() || state != StateEnum.STATE_UNREVIEWED.getCode()) {
                return Result.buildErrorResult(BizResultCodeEnum.STATE_MISMATCH.getMsg());
            }
            if (StringUtils.isBlank(reserveRecordPO.getReason())) {
                return Result.buildErrorResult(BizResultCodeEnum.REASON_NOT_NULL.getMsg());
            }
            content = reserveRecordPO.getReason() + " (CFMOTO机车文化展厅)";
        } else {
            // 接口不支持的操作
            return Result.buildErrorResult(BizResultCodeEnum.INVALID_OPERATION.getMsg());
        }

        reserveRecordPOMapper.updateByPrimaryKeySelective(reserveRecordPO);
        SmsUtil.sendSms(sms.getExtno(), sms.getAccount(), sms.getPassword(), phone, content);
        return Result.buildSuccessResult();
    }

    public PageResponse<ReserveRuleConfigBO> pageConfig(Long pageNo, Long pageSize) {
        Page page = new Page();
        page.setCurrent(pageNo);
        page.setSize(pageSize);
        IPage<Date> pageData = reserveRuleConfigPOMapper.getRuleRecords(page);
        List<Date> ruleDateList = pageData.getRecords();
        List<ReserveRuleConfigBO> configList = new ArrayList();

        for (Date ruleDate : ruleDateList) {
            ReserveRuleConfigBO ruleConfig = new ReserveRuleConfigBO();
            ruleConfig.setRuleDate(ruleDate);
            List<ReserveRuleDateBO> dateList = itemConfig(ruleDate);
            ruleConfig.setDateList(dateList);
            configList.add(ruleConfig);
        }
        return new PageResponse<>(configList, pageNo, pageData.getTotal(), pageSize);
    }

    public List<ReserveRuleDateBO> itemConfig(Date ruleDate) {
        List<ReserveRuleConfigPO> records = reserveRuleConfigPOMapper.getRuleRecordsByDate(ruleDate);
        List<ReserveRuleDateBO> reserveRuleBOS = BeanConvertorUtils.copyList(records, ReserveRuleDateBO.class);
        for (ReserveRuleDateBO reserveBO : reserveRuleBOS) {
            reserveBO.setRuleTime(reserveBO.getRuleStartTm() + "-" + reserveBO.getRuleEndTm());
        }
        return reserveRuleBOS;
    }

    public List<Map<String, String>> getMapList(Date date, String formatDate) {
        ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
        reserveRecordPO.setReserveDate(date);
        reserveRecordPO.setType(TypeEnum.TYPE_PERSONAL.getCode());
        reserveRecordPO.setState(StateEnum.STATE_CANCELLED.getCode());
        List<ReserveRecordPO> reserveRecordList = reserveRecordPOMapper.selectBySelective(reserveRecordPO);
        List<Map<String, String>> mapList = new ArrayList();
        for (ReserveRecordPO recordPO : reserveRecordList) {
            Map<String, String> map = new HashMap();
            String[] split = recordPO.getReserveTime().split("-");
            String startTime = formatDate + split[0];
            String endTime = formatDate + split[1];
            map.put("start", CFDateUtils.formatDate(startTime));
            map.put("end", CFDateUtils.formatDate(endTime));
            mapList.add(map);
        }
        return mapList;
    }

    public List<Map<String, String>> getConfigMapList(Date date) {
        List<ReserveRuleConfigPO> records = reserveRuleConfigPOMapper.getRuleRecordsByDate(date);
        List<Map<String, String>> mapArrayList = new ArrayList<>();
        for (ReserveRuleConfigPO record : records) {
            Map<String, String> map = new HashMap<>();
            map.put("start", CFDateUtils.formatDate(date + record.getRuleStartTm()));
            map.put("end", CFDateUtils.formatDate(date + record.getRuleEndTm()));
            mapArrayList.add(map);
        }
        return mapArrayList;
    }

    public Result checkConfig(Long reserveRuleConfigId) {
        ReserveRuleConfigPO ruleConfig = reserveRuleConfigPOMapper.selectByPrimaryKey(reserveRuleConfigId);
        if (ruleConfig == null) {
            return Result.buildErrorResult(BizResultCodeEnum.NO_RECORD.getMsg());
        }
        Date date = ruleConfig.getRuleDate();
        String formatDate = DateFormatUtils.format(date, "yyyy-MM-dd");

        List<Map<String, String>> mapList = getMapList(date, formatDate);
        String startTime = formatDate + " " + ruleConfig.getRuleStartTm();
        String endTime = formatDate + " " + ruleConfig.getRuleEndTm();
        if (!CFDateUtils.isNormal(startTime, endTime, mapList)) {
            return Result.buildErrorResult(BizResultCodeEnum.DELETE_HAVE_RECORD.getMsg());
        }
        return Result.buildSuccessResult();
    }

    @Transactional
    public Result saveConfig(Date ruleDate, List<ReserveRuleAddDTO> saveListParams) {
        if (ruleDate == null) {
            return Result.buildErrorResult(BizResultCodeEnum.NULL_DATE.getMsg());
        }
        if (saveListParams.size() > 6) {
            return Result.buildErrorResult(BizResultCodeEnum.MAX_SIX_ONCE.getMsg());
        }
        List<ReserveRuleConfigPO> addList = new ArrayList();
        List<ReserveRuleConfigPO> updateList = new ArrayList();
        List<Long> deleteList = reserveRuleConfigPOMapper.getIdsByDate(ruleDate);
        for (ReserveRuleAddDTO param : saveListParams) {
            ReserveRuleConfigPO ruleConfig = new ReserveRuleConfigPO();
            BeanConvertorUtils.copy(param, ruleConfig);
            ruleConfig.setRuleDate(ruleDate);
            Long reserveRuleConfigId = param.getReserveRuleConfigId();
            if (reserveRuleConfigId == null) {
                addList.add(ruleConfig);
            } else {
                updateList.add(ruleConfig);
            }
            if (deleteList.contains(reserveRuleConfigId)) {
                deleteList.remove(reserveRuleConfigId);
            }
        }

        String date = DateFormatUtils.format(ruleDate, "yyyy-MM-dd");

        //批量删除操作
        if (CollectionUtil.isNotEmpty(deleteList)) {
            reserveRuleConfigPOMapper.deleteList(deleteList);
        }

        //批量修改操作
        if (CollectionUtil.isNotEmpty(updateList)) {
            List<Map<String, String>> mapArrayList = getConfigMapList(ruleDate);
            List<Map<String, String>> mapList = getMapList(ruleDate, date);
            for (ReserveRuleConfigPO updatePO : updateList) {
                String upStartTm = updatePO.getRuleStartTm();
                Integer ruleNumber = updatePO.getRuleNumber();
                String upEndTm = updatePO.getRuleEndTm();
                if (StringUtils.isBlank(upStartTm) || StringUtils.isBlank(upEndTm)) {
                    throw new BusinessException(BizResultCodeEnum.NO_TIME.getMsg());
                }
                if (ruleNumber == null) {
                    throw new BusinessException(BizResultCodeEnum.NO_NUMBER.getMsg());
                }
                //修改后的配置时间与其他的配置时间是否冲突
                //TODO 修改之后的时间也要判断冲突
                if (!CFDateUtils.isNormal(date + upStartTm, date + upEndTm, mapArrayList)) {
                    throw new BusinessException(BizResultCodeEnum.PERIOD_OVERLAP.getMsg());
                }
                //修改前的配置与预约记录是否有冲突
                ReserveRuleConfigPO configPO = reserveRuleConfigPOMapper.selectByPrimaryKey(updatePO.getReserveRuleConfigId());
                if (configPO == null) {
                    throw new BusinessException(BizResultCodeEnum.NO_RECORD.getMsg());
                }
                if (!configPO.getRuleDate().equals(ruleDate)) {
                    throw new BusinessException(BizResultCodeEnum.NO_DATE.getMsg());
                }
                String startTime = configPO.getRuleStartTm();
                String endTime = configPO.getRuleEndTm();
                if (upStartTm.equals(startTime) && upEndTm.equals(endTime)) {
                    if (!ruleNumber.equals(configPO.getRuleNumber())) {
                        ReserveRecordPO po = new ReserveRecordPO();
                        po.setReserveDate(ruleDate);
                        po.setType(TypeEnum.TYPE_PERSONAL.getCode());
                        po.setState(StateEnum.STATE_CANCELLED.getCode());
                        po.setReserveTime(startTime + "-" + endTime);
                        int count = reserveRecordPOMapper.countByReserveTime(po);
                        if (ruleNumber < count) {
                            throw new BusinessException(BizResultCodeEnum.ERROR_NUMBER.getMsg());
                        }
                    }
                } else {
                    if (!CFDateUtils.isNormal(date + startTime, date + endTime, mapList)) {
                        throw new BusinessException(BizResultCodeEnum.RECORD_CONFLICTS.getMsg());
                    }
                }
            }
            reserveRuleConfigPOMapper.updateRecords(updateList);
        }

        //批量新增并判断时间段重合
        if (CollectionUtil.isNotEmpty(addList)) {
            List<Map<String, String>> mapArrayList = getConfigMapList(ruleDate);
            for (ReserveRuleConfigPO addPO : addList) {
                String startTime = addPO.getRuleStartTm();
                String endTime = addPO.getRuleEndTm();
                if (StringUtils.isBlank(startTime) || StringUtils.isBlank(endTime)) {
                    throw new BusinessException(BizResultCodeEnum.NO_TIME.getMsg());
                }
                if (addPO.getRuleNumber() == null) {
                    throw new BusinessException(BizResultCodeEnum.NO_NUMBER.getMsg());
                }
                String startTm = date + startTime;
                String endTm = date + endTime;
                if (!CFDateUtils.isNormal(startTm, endTm, mapArrayList)) {
                    throw new BusinessException(BizResultCodeEnum.PERIOD_OVERLAP.getMsg());
                }
                Map<String, String> map = new HashMap<>();
                map.put("start", CFDateUtils.formatDate(startTm));
                map.put("end", CFDateUtils.formatDate(endTm));
                mapArrayList.add(map);
            }
            reserveRuleConfigPOMapper.insertList(addList);
        }
        return Result.buildSuccessResult();
    }

    public void createCalendars() throws Exception {
        Date date = new Date();
        String format = DateFormatUtils.format(date, "yyyy-MM-dd");
        ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
        reserveRecordPO.setReserveDate(date);
        reserveRecordPO.setState(StateEnum.STATE_PASSED.getCode());
        List<ReserveRecordPO> reserveRecordPOS = reserveRecordPOMapper.selectByDateSelective(reserveRecordPO);
        Map<String, Integer> map = new HashMap();
        for (ReserveRecordPO recordPO : reserveRecordPOS) {
            String time = recordPO.getReserveTime();
            Integer recordType = recordPO.getType();
            if (recordType == TypeEnum.TYPE_PERSONAL.getCode()) {
                if (map.containsKey(time)) {
                    map.put(time, map.get(time) + 1);
                } else {
                    map.put(time, 1);
                }
                continue;
            }
            String[] times = time.split("-");
            Date startDate = DateUtils.parseDate(format + times[0], "yyyy-MM-ddHH:mm");
            Date endDate = DateUtils.parseDate(format + times[1], "yyyy-MM-ddHH:mm");
            String type = TypeEnum.getName(recordType);
            String title = "线上预约参展访客：【" + type + "】 " + recordPO.getRecBusiness() + " 共" + recordPO.getRecNumber() + "个人";
            String desc = title + "通过线上访客系统预约参观展厅";
            DingFacadeClient.createCalendars(userId, title, desc, startDate, endDate);
        }
        //个人类型日程合并创建
        for (String time : map.keySet()) {
            String[] times = time.split("-");
            Date startDate = DateUtils.parseDate(format + times[0], "yyyy-MM-ddHH:mm");
            Date endDate = DateUtils.parseDate(format + times[1], "yyyy-MM-ddHH:mm");
            String title = "线上预约参展访客：【个人】 " + " 共" + map.get(time) + "个人";
            String desc = title + "通过线上访客系统预约参观展厅";
            DingFacadeClient.createCalendars(userId, title, desc, startDate, endDate);
        }
    }
}