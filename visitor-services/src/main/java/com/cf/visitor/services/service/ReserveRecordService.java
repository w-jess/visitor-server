package com.cf.visitor.services.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cf.support.result.PageResponse;
import com.cf.support.utils.BeanConvertorUtils;
import com.cf.uip.facade.bo.ReserveRecordBO;
import com.cf.uip.facade.dto.ReserveEvaluateDTO;
import com.cf.uip.facade.dto.ReserveRecordDTO;
import com.cf.visitor.dao.mapper.ReserveEvaluateMapper;
import com.cf.visitor.dao.mapper.ReserveRecordMapper;
import com.cf.visitor.dao.mapper.ReserveRuleMapper;
import com.cf.visitor.dao.po.ReserveEvaluatePO;
import com.cf.visitor.dao.po.ReserveRecordPO;
import com.cf.visitor.dao.po.ReserveRulePO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.time.DateFormatUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@Slf4j
public class ReserveRecordService {
    @Resource
    private ReserveRuleMapper reserveRuleMapper;

    @Resource
    private ReserveRecordMapper reserveRecordMapper;

    @Resource
    private ReserveEvaluateMapper reserveEvaluateMapper;

    public Boolean saveToReserveRecord(ReserveRecordDTO param) {
        /**
         * 如果是个人就在service层进行时间的再判断，调可选时间接口, 如果可以再插入数据库
         * 如果是团体，不用判断时间
         */
        if (param.getType() == 1) {
            Boolean flag = false;
            List<String> validateTimes = getValidateTime(param);
            for (String validateTime : validateTimes) {
                if (validateTime.equals(param.getReserveTime())) {
                    flag = true;
                }
            }
            if (!flag) {
                return false;
            }
            /**
             * 如果是个人的话自动通过，
             */
            param.setState(2);
        }
        ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
        BeanConvertorUtils.copy(param, reserveRecordPO);
        /**
         * 如果这个时间段已经不为空了，就直接返回失败
         */
        ReserveRecordPO rp = reserveRecordMapper.queryDataByDateAndUser(reserveRecordPO);
        if (rp != null) {
            return false;
        }
        reserveRecordMapper.insert(reserveRecordPO);
        return true;
    }


    /**
     * 获取可选日期
     * @return
     */
    public Set<Date> getValidDate() {
        List<ReserveRulePO> reserveRulePOS = reserveRuleMapper.queryAllDate();
        HashSet<Date> dates = new HashSet<>();
        ReserveRecordDTO reserveRecordDTO = new ReserveRecordDTO();
        for (ReserveRulePO reserveRulePO : reserveRulePOS) {
            /**
             * 在获取日期的时候就对可选时间进行判断，如果返回为空，那么就不进行返回
             */
            reserveRecordDTO.setReserveDate(reserveRulePO.getRuleDate());
            if(getValidateTime(reserveRecordDTO).size()==0){
                continue;
            }
            dates.add(reserveRulePO.getRuleDate());
        }
        return dates;
    }

    public List<String> getValidateTime(ReserveRecordDTO param) {
        List<ReserveRulePO> reserveRulePOS = reserveRuleMapper.queryTimeByDate(param.getReserveDate());
        List<ReserveRecordPO> reserveRecordPOS = reserveRecordMapper.queryTimeByDate(param.getReserveDate());
        ArrayList<String> timeArr = new ArrayList<>();
        for (ReserveRulePO reserveRulePO : reserveRulePOS) {
            Integer num = 0;
            /**
             * 将开始时间，结束时间拼接起来
             */
            String ruleTime = reserveRulePO.getRuleStartTm() + "-" + reserveRulePO.getRuleEndTm();
            for (ReserveRecordPO reserveRecordPO : reserveRecordPOS) {
                if (ruleTime.equals(reserveRecordPO.getReserveTime())) {
                    num += reserveRecordPO.getRecNumber();
                }
            }
            String currentDate = DateFormatUtils.format(reserveRulePO.getRuleDate(), "yyyy-MM-dd");
            /**
             * 判断当前时间是否在预约时间段之前，不在的话就continue
             */
            if (belongCalendar(currentDate+" "+ reserveRulePO.getRuleStartTm(), currentDate+" "+reserveRulePO.getRuleEndTm(), "yyyy-MM-dd HH:mm")!=1){
                continue;
            }
            // 团体人数和时间都没有限制,个人的时候，人数小于配置人数就可以，等于的时候就不返回了
            if (num < reserveRulePO.getRuleNumber()) {
                timeArr.add(ruleTime);
            }
        }
        return timeArr;
    }

    /**
     * 获取预约记录接口
     * @param param
     * @return
     */
    public PageResponse<ReserveRecordBO> getReserveRecords(ReserveRecordDTO param) {
        Page page = new Page();
        page.setCurrent(param.getPageNo());
        page.setSize(param.getPageSize());

        ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
        BeanConvertorUtils.copy(param, reserveRecordPO);
        IPage<ReserveRecordPO> currentUserDate = reserveRecordMapper.getCurrentUserDate(page, reserveRecordPO);
        List<ReserveRecordPO> records = currentUserDate.getRecords();
        for (ReserveRecordPO record : records) {
            Date reserveDate = record.getReserveDate();
            String[] times = record.getReserveTime().split("-");
            String formatDate = DateFormatUtils.format(reserveDate, "yyyy-MM-dd");
            /**
             * 预约时间之前，如果已通过，就设置有取消入口
             */
            if (belongCalendar(formatDate + " " + times[0], formatDate + " " + times[1], "yyyy-MM-dd HH:mm") == 1 && record.getState() == 2) {
                record.setState(7);
            }
            /**
             * 预约时间之后，如果是已通过状态或者有取消入口状态就设置为8，评价
             */
            if (belongCalendar(formatDate + " " + times[0], formatDate + " " + times[1], "yyyy-MM-dd HH:mm") == 2 && (record.getState() == 2 || record.getState() == 7)) {
                record.setState(8);
            }
            /**
             * TODO:预约时间段内显示已到达
             */
            if (belongCalendar(formatDate + " " + times[0], formatDate + " " + times[1], "yyyy-MM-dd HH:mm") == 0){
                record.setState(5);
            }
        }
        List<ReserveRecordBO> reserveRecordBOS = BeanConvertorUtils.copyList(records, ReserveRecordBO.class);
        return new PageResponse<>(reserveRecordBOS, param.getPageNo(), currentUserDate.getTotal(), param.getPageSize());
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

        SimpleDateFormat df = new SimpleDateFormat(format);
        Date nowTime = null;
        Date beginTime = null;
        Date endTime = null;
        try {
            nowTime = df.parse(df.format(new Date()));
            beginTime = df.parse(beginTimeStr);
            endTime = df.parse(endTimeStr);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Calendar date = Calendar.getInstance();
        date.setTime(nowTime);

        Calendar begin = Calendar.getInstance();
        begin.setTime(beginTime);

        Calendar end = Calendar.getInstance();
        end.setTime(endTime);
        if (date.before(begin)) {
            return 1;
        } else if (date.after(end)) {
            return 2;
        }
        return 0;
    }


    /**
     * 访客已到达接口
     * @param reserveRecordId
     * @return
     */
    public Boolean arrive(Long reserveRecordId) {
        ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
        reserveRecordPO.setReserveRecordId(reserveRecordId);
        /**
         * 查询当前state状态是否是已通过
         */
        ReserveRecordPO queryReserveRecord = reserveRecordMapper.queryCurrentStateByReserveRecordId(reserveRecordPO);
        /**
         * 如果获取到的状态不为已通过并且有取消接口状态
         */
        System.out.println(queryReserveRecord.getState());
        if (queryReserveRecord.getState() != 2 && queryReserveRecord.getState() != 7) {
            return false;
        }
        /**
         * 选取当前用户，将预约记录表中state状态置为5，recordId= recordId
         */
        reserveRecordPO.setState(5);
        reserveRecordMapper.updateStateByReserveRecordId(reserveRecordPO);
        return true;
    }

    /**
     * 访客取消接口
     * @param reserveRecordId
     * @return
     */
    public Boolean cancel(Long reserveRecordId) {
        /**
         * 更新预约记录表的State字段为4，已取消
         */
        ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
        reserveRecordPO.setState(4);
        reserveRecordPO.setReserveRecordId(reserveRecordId);
        /**
         * 判断当前状态是否是已通过
         */
        if (reserveRecordMapper.queryCurrentStateByReserveRecordId(reserveRecordPO).getState() != 2) {
            return false;
        }

        reserveRecordMapper.updateStateByReserveRecordId(reserveRecordPO);
        return true;
    }

    /**
     * 访客评价接口
     * @param reserveEvaluateDTO
     * @return
     */
    public Boolean evaluate(ReserveEvaluateDTO reserveEvaluateDTO) {
        ReserveEvaluatePO reserveEvaluatePO = new ReserveEvaluatePO();
        BeanConvertorUtils.copy(reserveEvaluateDTO, reserveEvaluatePO);
        /**
         * 判断当前状态是不是评价
         */
        ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
        reserveRecordPO.setReserveRecordId(reserveEvaluatePO.getReserveRecordId());
        ReserveRecordPO currentReserveRecord = reserveRecordMapper.queryCurrentStateByReserveRecordId(reserveRecordPO);
        // 如果记录为空，或者状态不是评价，那就是恶意调接口，
        if(currentReserveRecord==null||currentReserveRecord.getState()!=8){
            return false;
        }
        /**
         * 先判断是否已评价, 再插入数据库
         */
        if (reserveEvaluateMapper.queryEvaluateByReserveEvaluate(reserveEvaluatePO.getReserveRecordId()) != null) {
            return false;
        }
        reserveEvaluateMapper.insert(reserveEvaluatePO);
        /**
         * 然后更新记录表中state字段
         */
        reserveRecordPO.setState(6);
        reserveRecordMapper.updateStateByReserveRecordId(reserveRecordPO);
        return true;
    }
}
