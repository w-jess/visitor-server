package com.cf.visitor.services.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cf.support.exception.BusinessException;
import com.cf.support.result.PageResponse;
import com.cf.support.result.Result;
import com.cf.support.utils.BeanConvertorUtils;
import com.cf.support.utils.SmsUtil;
import com.cf.uip.facade.bo.ReserveRecordBO;
import com.cf.uip.facade.bo.ReserveValidDateBO;
import com.cf.uip.facade.bo.ReserveValidTimeBO;
import com.cf.uip.facade.dto.ReserveEvaluateDTO;
import com.cf.uip.facade.dto.ReserveRecordDTO;
import com.cf.uip.facade.enums.BizResultCodeEnum;
import com.cf.uip.facade.enums.OptStateEnum;
import com.cf.uip.facade.enums.StateEnum;
import com.cf.uip.facade.enums.TypeEnum;
import com.cf.visitor.dao.mapper.ReserveEvaluateMapper;
import com.cf.visitor.dao.mapper.ReserveRecordPOMapper;
import com.cf.visitor.dao.mapper.ReserveRuleConfigPOMapper;
import com.cf.visitor.dao.po.ReserveEvaluatePO;
import com.cf.visitor.dao.po.ReserveRecordPO;
import com.cf.visitor.dao.po.ReserveRuleConfigPO;
import com.cf.visitor.services.integration.DingFacadeClient;
import com.cf.visitor.services.integration.SmsClient;
import com.cf.visitor.services.properties.SmsProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.time.DateFormatUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.ParseException;
import java.util.*;

@Service
@Slf4j
public class ReserveRecordService {
    @Resource
    private ReserveRuleConfigPOMapper reserveRuleMapper;

    @Resource
    private ReserveRecordPOMapper reserveRecordMapper;

    @Resource
    private ReserveEvaluateMapper reserveEvaluateMapper;

    @Autowired
    private SmsProperties sms;

    @Value("${dingCalendar.userId}")
    private String userId;

    @Resource
    private SmsClient smsClient;

    public Result saveToReserveRecord(ReserveRecordDTO param) {


        /**
         * 如果是个人就在service层进行时间的再判断，调可选时间接口, 如果可以再插入数据库
         * 如果是团体，不用判断时间
         */
        ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
        BeanConvertorUtils.copy(param, reserveRecordPO);
        if (param.getType() == TypeEnum.TYPE_PERSONAL.getCode()) {
            /**
             * 判断时间段是否在当前日期之前
             */
            String formatDate = DateFormatUtils.format(param.getReserveDate(), "yyyy-MM-dd");
            String[] times = param.getReserveTime().split("-");
            if (belongCalendar(formatDate + " " + times[0], formatDate + " " + times[1], "yyyy-MM-dd HH:mm") == 2) {
                return Result.buildResult(BizResultCodeEnum.CANNOT_RESERVE_DATE_BEFORE);
            }

            Boolean flag = false;
            List<ReserveValidTimeBO> validateTimes = getValidateTime(param.getReserveDate());

            flag = validateTimes.stream().anyMatch(validateTime -> validateTime.getText().equals(param.getReserveTime()));
            if (!flag) {
                return Result.buildResult(BizResultCodeEnum.NO_LEFT_NUMBER_CHOICE);
            }
            /**
             * 如果是个人的话自动通过，
             * 钉钉通知管理员，短信通知访客
             */
            reserveRecordPO.setState(StateEnum.STATE_PASSED.getCode());
            // 需求更改：同一个时间段只能约一次，根据手机号判断
            List<ReserveRecordPO> rp = reserveRecordMapper.queryDataByDateAndTel(reserveRecordPO);
            for (ReserveRecordPO recordPO : rp) {
                // 个人取消预约后又反悔了，又要预约
                if (recordPO.getReserveTime().equals(param.getReserveTime()) && recordPO.getState() != StateEnum.STATE_CANCELLED.getCode()) {
                    return Result.buildResult(BizResultCodeEnum.ALREADY_RESERVED);
                }
            }
        }
        /**
         * 如果已经预约过一次，就直接返回失败
         */
        reserveRecordMapper.insert(reserveRecordPO);
        // 政务参观显示对接人姓名和电话
        String phone = param.getTel() == null || param.getType() == TypeEnum.TYPE_GOVERNMENT_VISIT.getCode() ? param.getDepTel() : param.getTel();
        if (param.getType() == 1) {
            /**
             * 如果个人预约，自动通过申请，并发送短信
             */
            smsSend(phone);
        }
        /**
         * 钉钉通知
         */
        dingTalkSend(param, (StringUtils.isBlank(param.getName()) || param.getType() == TypeEnum.TYPE_GOVERNMENT_VISIT.getCode() || param.getType() == TypeEnum.TYPE_BUSINESS_VISIT.getCode() ? param.getDepName() : param.getName()) + "(" + TypeEnum.getName(param.getType()) + ")", param.getRecBusiness(), phone);
        return Result.buildSuccessResult();
    }

    // 发短信
    private void smsSend(String phone) {
        smsClient.sendSms(sms.getExtno(), sms.getAccount(), sms.getPassword(), phone, "您好！您已预约成功，点击小程序了解详情。请按预约时间准时前往，CFMOTO期待您的到来！温馨提示：如不能按时到达请提前取消预约。地址：临平区绿洲路16号春风动力南园区(CFMOTO机车文化展厅)");
    }

    // 钉钉通知
    private void dingTalkSend(ReserveRecordDTO param, String name, String recBussiness, String phone) {
        String timeStr = "";
        try {
            timeStr = DateFormatUtils.format(DateUtils.parseDate(DateFormatUtils.format(param.getReserveDate(), "yyyy-MM-dd") + " " + param.getReserveTime().split("-")[0], "yyyy-MM-dd HH:mm"), "MM月dd日 HH时mm分");
        } catch (ParseException e) {
            log.error("parse date error:{}", e);
        }
        recBussiness = StringUtils.isNotBlank(recBussiness) ? "来访单位：" + recBussiness + ",\n" : "";
        String msg = "【CFMOTO机车文化展厅】预约通知 \n" +
                "您有新的预约申请，请查看" + name + "提交申请，\n" +
                "预约时间" + timeStr + "，\n" +
                recBussiness +
                "联系电话：" + phone + " \n";
        log.info("ding_test_msg_body_function:{}", phone);
        DingFacadeClient.reservePush(msg);
        log.info("/n{}", msg);
    }

    private void dingTalkSend(ReserveRecordPO queryReserveRecord) {
        String msg = String.format("【CFMOTO机车文化展厅】 访客到达通知\n" +
                "您的客人%s已到达，请前往等候。", (StringUtils.isBlank(queryReserveRecord.getName()) || queryReserveRecord.getType() == TypeEnum.TYPE_BUSINESS_VISIT.getCode() || TypeEnum.TYPE_GOVERNMENT_VISIT.getCode() == queryReserveRecord.getType() ? queryReserveRecord.getDepName() : queryReserveRecord.getName()) + "(" + TypeEnum.getName(queryReserveRecord.getType()) + ")");
        DingFacadeClient.reservePush(msg);
    }

    private void dingTalkSend(ReserveRecordPO reserveRecord, String name) {
        String timeStr = "";
        try {
            timeStr = DateFormatUtils.format(DateUtils.parseDate(DateFormatUtils.format(reserveRecord.getReserveDate(), "yyyy-MM-dd") + " " + reserveRecord.getReserveTime().split("-")[0], "yyyy-MM-dd HH:mm"), "MM月dd日 HH时mm分");
        } catch (ParseException e) {
            log.error("parse date error:{}", e);
        }
        String msg = String.format("【CFMOTO机车文化展厅】取消预约通知\n" +
                "您有一条预约已取消：\n" +
                "%s已取消%s的参观预约，请及时处理！", name, timeStr);
        DingFacadeClient.reservePush(msg);
    }

    /**
     * 获取可选日期
     *
     * @return
     */
    public List<ReserveValidDateBO> getValidDate() {
        List<ReserveRuleConfigPO> reserveRulePOS = reserveRuleMapper.queryDatesBiggerThanNow();
        ArrayList<ReserveValidDateBO> dates = new ArrayList<>();
        LinkedHashSet<Date> sets = new LinkedHashSet<>();

        for (ReserveRuleConfigPO reserveRulePO : reserveRulePOS) {
            sets.add(reserveRulePO.getRuleDate());
        }
        for (Date ruleDate : sets) {
            ReserveValidDateBO reserveValidDateBO = new ReserveValidDateBO();
            /**
             * 在获取日期的时候就对可选时间进行判断，如果返回为空，那么就不进行返回
             */
            List<ReserveValidTimeBO> validateTimeList = getValidateTime(ruleDate);
            if (validateTimeList.isEmpty()) {
                continue;
            }
            reserveValidDateBO.setValue(ruleDate);
            reserveValidDateBO.setText(DateFormatUtils.format(ruleDate, "yyyy-MM-dd"));
            reserveValidDateBO.setChildren(validateTimeList);
            dates.add(reserveValidDateBO);
        }
        return dates;
    }

    public List<ReserveValidTimeBO> getValidateTime(Date reserveDate) {
        List<ReserveRuleConfigPO> reserveRulePOS = reserveRuleMapper.queryTimeByDate(reserveDate);
        ReserveRecordPO recordPO = new ReserveRecordPO();
        recordPO.setReserveDate(reserveDate);
        List<ReserveRecordPO> reserveRecordPOS = reserveRecordMapper.selectByDateSelective(recordPO);
        HashMap<String, Integer> map = new HashMap<>();
        for (ReserveRecordPO reserveRecordPO : reserveRecordPOS) {
            String reserveTime = DateFormatUtils.format(reserveRecordPO.getReserveDate(), "yyyy-MM-dd") + " " + reserveRecordPO.getReserveTime();
            Integer pre = map.get(reserveTime) == null ? 0 : map.get(reserveTime);
            // 把已取消的也加进去, 状态不为已取消
            if (reserveRecordPO.getState() != StateEnum.STATE_CANCELLED.getCode()) {
                map.put(reserveTime, reserveRecordPO.getRecNumber() + pre);
            }
        }
        ArrayList<ReserveValidTimeBO> timeArr = new ArrayList<>();
        for (ReserveRuleConfigPO reserveRulePO : reserveRulePOS) {
            Integer num = 0;
            /**
             * 将开始时间，结束时间拼接起来
             */
            String ruleTime = reserveRulePO.getRuleStartTm() + "-" + reserveRulePO.getRuleEndTm();
            String compareTime = DateFormatUtils.format(reserveRulePO.getRuleDate(), "yyyy-MM-dd") + " " + ruleTime;
            Integer recNum = map.get(compareTime);
            if (map.get(compareTime) != null) {
                num += recNum;
            }
            String currentDate = DateFormatUtils.format(reserveRulePO.getRuleDate(), "yyyy-MM-dd");
            /**
             * 判断当前时间是否在预约时间段之前，不在的话就continue
             */
            if (belongCalendar(currentDate + " " + reserveRulePO.getRuleStartTm(), currentDate + " " + reserveRulePO.getRuleEndTm(), "yyyy-MM-dd HH:mm") != 1) {
                continue;
            }
            // 团体人数和时间都没有限制,个人的时候，人数小于配置人数就可以，等于的时候就不返回了
            if (num < reserveRulePO.getRuleNumber()) {
                ReserveValidTimeBO reserveValidTimeBO = new ReserveValidTimeBO();
                reserveValidTimeBO.setText(ruleTime);
                reserveValidTimeBO.setValue(DateFormatUtils.format(reserveDate, "yyyy-MM-dd") + " " + ruleTime);
                timeArr.add(reserveValidTimeBO);
            }

        }
        return timeArr;
    }

    /**
     * 获取预约记录接口
     *
     * @param param
     * @return
     */
    public PageResponse<ReserveRecordBO> getReserveRecords(ReserveRecordDTO param) {
        Page page = new Page();
        page.setCurrent(param.getPageNo());
        page.setSize(param.getPageSize());

        ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
        BeanConvertorUtils.copy(param, reserveRecordPO);
        IPage<ReserveRecordPO> currentUserDate = reserveRecordMapper.getCurrentUser(page, reserveRecordPO);
        List<ReserveRecordPO> records = currentUserDate.getRecords();
        List<ReserveRecordBO> reserveRecordBOS = BeanConvertorUtils.copyList(records, ReserveRecordBO.class);
        for (ReserveRecordBO record : reserveRecordBOS) {
            setOptState(record);
            /**
             * 新增未审核状态有取消入口
             */
            if (record.getState() == StateEnum.STATE_UNREVIEWED.getCode()) {
                record.setOptState(OptStateEnum.STATE_TO_BE_CANCELLED.getCode());
            }
            /**
             * 已评价状态
             * nil： 无操作
             */

            record.setRecTime(DateFormatUtils.format(record.getReserveDate(), "yyyy/MM/dd") + " " + record.getReserveTime());
        }
        return new PageResponse<>(reserveRecordBOS, param.getPageNo(), currentUserDate.getTotal(), param.getPageSize());
    }

    /**
     * 设置OptState
     *
     * @param record
     */
    private void setOptState(ReserveRecordBO record) {
        Date reserveDate = record.getReserveDate();
        String[] times = record.getReserveTime().split("-");
        String formatDate = DateFormatUtils.format(reserveDate, "yyyy-MM-dd");
        /**
         * 预约时间之前，如果已通过，就设置有取消入口
         */
        if (belongCalendar(formatDate + " " + times[0], formatDate + " " + times[1], "yyyy-MM-dd HH:mm") == 1 && record.getState() == StateEnum.STATE_PASSED.getCode()) {
            record.setOptState(OptStateEnum.STATE_TO_BE_CANCELLED.getCode());
        }
        /**
         * 预约时间之后，如果是已通过状态或者有到达态就设置为评价
         */
        if (belongCalendar(formatDate + " " + times[0], formatDate + " " + times[1], "yyyy-MM-dd HH:mm") == 2 && (record.getState() == StateEnum.STATE_PASSED.getCode()) || record.getState() == StateEnum.STATE_ARRIVED.getCode()) {
            record.setOptState(OptStateEnum.STATE_TO_BE_EVALUATED.getCode());
        }
        /**
         * 在通过的前提下，预约时间内 , 显示已到达 （在时间段内&&已通过）||（在时间段内&&已到达）
         */
        if ((belongCalendar(formatDate + " " + times[0], formatDate + " " + times[1], "yyyy-MM-dd HH:mm") == 0 && record.getState() == StateEnum.STATE_PASSED.getCode()) || ((belongCalendar(formatDate + " " + times[0], formatDate + " " + times[1], "yyyy-MM-dd HH:mm") == 0 && record.getState() == StateEnum.STATE_ARRIVED.getCode()))) {
            record.setOptState(OptStateEnum.STATE_ARRIVED.getCode());
        }
        /**
         * 新增未审核状态有取消入口
         */
        if (record.getState() == StateEnum.STATE_UNREVIEWED.getCode()) {
            record.setOptState(OptStateEnum.STATE_TO_BE_CANCELLED.getCode());
        }
    }

    /**
     * 判断当前时间是否在时间段内
     *
     * @param beginTimeStr 起始时间，格式应与format匹配
     * @param endTimeStr   结束时间，格式应与format匹配
     * @param format       时间格式，如HH:mm:ss
     * @return Integer
     */
    public Integer belongCalendar(String beginTimeStr, String endTimeStr, String format) {
        /* 1.当前时间在时间段开始之前, 2.在结束时间之后，0.在时间段*/
        try {
            Date date = new Date();
            if (DateUtils.parseDate(beginTimeStr, format).getTime() > date.getTime()) {
                return 1;
            } else if (DateUtils.parseDate(endTimeStr, format).getTime() < date.getTime()) {
                return 2;
            } else {
                return 0;
            }
        } catch (ParseException e) {
            log.error("parse date err:{}", e);
        }
        return 0;
    }


    /**
     * 访客已到达接口
     *
     * @param reserveRecordId
     * @return
     */
    public Result arrive(Long reserveRecordId) {
        if (reserveRecordId == 0) {
            return Result.buildErrorResult("id不能为空");
        }
        /**
         * 查询当前state状态是否是已通过
         */
        ReserveRecordPO queryReserveRecord = reserveRecordMapper.queryCurrentReserveRecord(reserveRecordId);
        /**
         * 预约时间之后无法点击已到达
         */
        String formatDate = DateFormatUtils.format(queryReserveRecord.getReserveDate(), "yyyy-MM-dd");
        String[] times = queryReserveRecord.getReserveTime().split("-");
        if (belongCalendar(formatDate + " " + times[0], formatDate + " " + times[1], "yyyy-MM-dd HH:mm") == 2) {
            return Result.buildResult(BizResultCodeEnum.CANNOT_ARRIVE_AFTER_RESERVE_TIME);
        }
        /**
         * 已到达再次点击，提示已通知管理员
         */
        if (queryReserveRecord.getState() == StateEnum.STATE_ARRIVED.getCode()) {
            return Result.buildResult(BizResultCodeEnum.ALREADY_NOTICE_ADMINISTRATOR);
        }
        /**
         * 如果获取到的状态不为已通过
         */
        if (queryReserveRecord.getState() != StateEnum.STATE_PASSED.getCode()) {
            return Result.buildResult(BizResultCodeEnum.UNREVIEWWD_RESERVE_RECORD);
        }
        /**
         * 选取当前用户，将预约记录表中state状态置为5，recordId= recordId
         */
        reserveRecordMapper.updateStateByReserveRecordId(reserveRecordId, StateEnum.STATE_ARRIVED.getCode());
        /**
         * 钉钉通知管理员
         */
        dingTalkSend(queryReserveRecord);
        return Result.buildSuccessResult();
    }

    /**
     * 访客取消接口
     *
     * @param reserveRecordId
     * @return
     */
    public Result cancel(Long reserveRecordId) {
        /**
         * 判断当前状态是否是已通过,或未审核
         */
        ReserveRecordPO reserveRecord = reserveRecordMapper.queryCurrentReserveRecord(reserveRecordId);
        if (reserveRecord.getState() != StateEnum.STATE_PASSED.getCode() && reserveRecord.getState() != StateEnum.STATE_UNREVIEWED.getCode()) {
            return Result.buildErrorResult("当前状态已改变，请刷新页面重新操作");
        }
        /**
         * 预约时间之前才能取消
         */
        String formatDate = DateFormatUtils.format(reserveRecord.getReserveDate(), "yyyy-MM-dd");
        String[] times = reserveRecord.getReserveTime().split("-");
        if (belongCalendar(formatDate + " " + times[0], formatDate + " " + times[1], "yyyy-MM-dd HH:mm") != 1) {
            return Result.buildResult(BizResultCodeEnum.CANNOT_CANCEL_BEFORE_REVERSED_TIME);
        }
        /**
         * 更新预约记录表的State字段为4，已取消
         */
        reserveRecordMapper.updateStateByReserveRecordId(reserveRecordId, StateEnum.STATE_CANCELLED.getCode());

        /**
         * 钉钉发送消息通知
         */
        dingTalkSend(reserveRecord, (StringUtils.isBlank(reserveRecord.getName()) || reserveRecord.getType() == TypeEnum.TYPE_GOVERNMENT_VISIT.getCode() || reserveRecord.getType() == TypeEnum.TYPE_BUSINESS_VISIT.getCode() ? reserveRecord.getDepName() : reserveRecord.getName()) + "(" + TypeEnum.getName(reserveRecord.getType()) + ")");
        return Result.buildSuccessResult();
    }

    /**
     * 访客评价接口
     *
     * @param reserveEvaluateDTO
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public Result evaluate(ReserveEvaluateDTO reserveEvaluateDTO) throws BusinessException {
        if (reserveEvaluateDTO.getReserveRecordId() == 0) {
            return Result.buildErrorResult("id不能为空");
        }
        ReserveEvaluatePO reserveEvaluatePO = new ReserveEvaluatePO();
        BeanConvertorUtils.copy(reserveEvaluateDTO, reserveEvaluatePO);
        /**
         * 判断当前状态是不是评价
         */
        Long reserveRecordId = reserveEvaluatePO.getReserveRecordId();
        ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
        reserveRecordPO.setReserveRecordId(reserveRecordId);
        ReserveRecordPO currentReserveRecord = reserveRecordMapper.queryCurrentReserveRecord(reserveRecordId);
        /**
         * 如果记录为空那就是恶意调接口，
         */
        if (currentReserveRecord == null) {
            return Result.buildErrorResult("当前无待评价的记录，评价失败");
        }
        /**
         * 判断当前时间是否在预约时间之后, 不是就抛异常
         */
        String formatDate = DateFormatUtils.format(currentReserveRecord.getReserveDate(), "yyyy-MM-dd");
        String[] times = currentReserveRecord.getReserveTime().split("-");
        if (belongCalendar(formatDate + " " + times[0], formatDate + " " + times[1], "yyyy-MM-dd HH:mm") != 2) {
            return Result.buildResult(BizResultCodeEnum.CANNOT_EVALUATE_BEFORE_REVERSED_TIME);
        }
        /**
         * 先判断是否已评价, 再插入数据库
         */
        if (reserveEvaluateMapper.queryEvaluateByReserveEvaluate(reserveRecordId) != null) {
            return Result.buildResult(BizResultCodeEnum.EVALUATED_ALREADY);
        }
        reserveEvaluateMapper.insert(reserveEvaluatePO);
        /**
         * 然后更新记录表中state字段
         */
        reserveRecordMapper.updateStateByReserveRecordId(reserveRecordId, StateEnum.STATE_EVALUATED.getCode());
        return Result.buildSuccessResult();
    }

    /**
     * 获取预约记录详情
     *
     * @param reserveRecordId
     * @return
     */
    public Result<ReserveRecordBO> getDetail(Long reserveRecordId) {
        ReserveRecordPO reserveRecordPO = reserveRecordMapper.queryCurrentReserveRecord(reserveRecordId);
        if (reserveRecordPO == null) {
            // 查询无记录
            return Result.buildResult(BizResultCodeEnum.NO_RESERVERECORD_EXISTED);
        }
        ReserveRecordBO reserveRecordBO = new ReserveRecordBO();
        BeanConvertorUtils.copy(reserveRecordPO, reserveRecordBO);
        reserveRecordBO.setRecTime(DateFormatUtils.format(reserveRecordBO.getReserveDate(), "yyyy/MM/dd") + " " + reserveRecordBO.getReserveTime());

        /**
         * 设置评价
         */
        if (reserveRecordBO.getState() == StateEnum.STATE_EVALUATED.getCode()) {
            ReserveEvaluatePO evaluatePO = reserveEvaluateMapper.queryEvaluateByReserveEvaluate(reserveRecordId);
            BeanConvertorUtils.copy(evaluatePO, reserveRecordBO);
        }
        /**
         * 设置optState
         */
        setOptState(reserveRecordBO);
        return Result.buildSuccessResult(reserveRecordBO);
    }
}
