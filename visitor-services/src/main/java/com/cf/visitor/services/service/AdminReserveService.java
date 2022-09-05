package com.cf.visitor.services.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cf.support.handler.GlobalExceptionHandler;
import com.cf.support.result.PageResponse;
import com.cf.support.result.Result;
import com.cf.support.utils.BeanConvertorUtils;
import com.cf.uip.facade.bo.ReserveRecordBO;
import com.cf.uip.facade.bo.ReserveRuleConfigBO;
import com.cf.uip.facade.dto.*;
import com.cf.visitor.dao.mapper.ReserveRecordPOMapper;
import com.cf.visitor.dao.mapper.ReserveRuleConfigPOMapper;
import com.cf.visitor.dao.po.ReserveRecordPO;
import com.cf.visitor.dao.po.ReserveRuleConfigPO;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

import static com.cf.support.utils.CFDateUtils.formatDate;
import static com.cf.support.utils.CFDateUtils.isNormal;

@Service
public class AdminReserveService {

	@Resource
	private ReserveRecordPOMapper reserveRecordPOMapper;

	@Resource
	private ReserveRuleConfigPOMapper reserveRuleConfigPOMapper;

	public PageResponse<ReserveRecordBO> pageRecord(ReserveRecordDTO param){
		ReserveRecordPO rs = new ReserveRecordPO();
		BeanConvertorUtils.copy(param, rs);

		Page page = new Page();
		page.setCurrent(param.getPageNo());
		page.setSize(param.getPageSize());
		IPage<ReserveRecordPO> reserveRecords = reserveRecordPOMapper.getReserveRecords(page,rs);
		List<ReserveRecordPO> records = reserveRecords.getRecords();
		List<ReserveRecordBO> reserveRecordBOS = BeanConvertorUtils.copyList(records, ReserveRecordBO.class);
		for(ReserveRecordPO recordPO:records){
			for(ReserveRecordBO recordBO:reserveRecordBOS){
				if(!recordPO.getReserveRecordId().equals(recordBO.getReserveRecordId()))
				{
					continue;
				}
				String recTime = DateFormatUtils.format(recordPO.getReserveDate(),"yyyy-MM-dd") + " " + recordPO.getReserveTime();
				recordBO.setRecTime(recTime);
			}
		}
		return new PageResponse<>(reserveRecordBOS, param.getPageNo(), reserveRecords.getTotal(), param.getPageSize());
	}

	public ReserveRecordBO detailRecord(Long reserveRecordId){
		ReserveRecordPO record = reserveRecordPOMapper.selectByPrimaryKey(reserveRecordId);
		ReserveRecordBO recordBO = new ReserveRecordBO();
		BeanConvertorUtils.copy(record,recordBO);
		return recordBO;
	}

	public Result optRecord(ReserveOptDTO param){
		ReserveRecordPO rs = new ReserveRecordPO();
		BeanConvertorUtils.copy(param,rs);
		reserveRecordPOMapper.updateByPrimaryKeySelective(rs);
		return Result.buildSuccessResult();
	}

	public PageResponse<ReserveRuleConfigBO> pageConfig(Long pageNo,Long pageSize) {
		Page page = new Page();
		page.setCurrent(pageNo);
		page.setSize(pageSize);
		IPage<ReserveRuleConfigPO> ruleRecords = reserveRuleConfigPOMapper.getRuleRecords(page);
		List<ReserveRuleConfigPO> records = ruleRecords.getRecords();
		List<ReserveRuleConfigBO> reserveRuleBOS = BeanConvertorUtils.copyList(records, ReserveRuleConfigBO.class);
		for (ReserveRuleConfigPO record:records){
			for(ReserveRuleConfigBO recordBO:reserveRuleBOS){
				if(record.getReserveRuleConfigId().equals(recordBO.getReserveRuleConfigId())){
					recordBO.setRuleTime(record.getRuleStartTm()+"-"+record.getRuleEndTm());
				}
			}
		}
		return new PageResponse<>(reserveRuleBOS, pageNo, ruleRecords.getTotal(), pageSize);
	}

	public List<ReserveRuleConfigBO> itemConfig(Date ruleDate){
		List<ReserveRuleConfigPO> records = reserveRuleConfigPOMapper.getRuleRecordsByDate(ruleDate);
		List<ReserveRuleConfigBO> reserveRuleConfigBOS = BeanConvertorUtils.copyList(records, ReserveRuleConfigBO.class);
		for (ReserveRuleConfigPO record : records) {
			for (ReserveRuleConfigBO recordBO : reserveRuleConfigBOS) {
				if (record.getReserveRuleConfigId().equals(recordBO.getReserveRuleConfigId())) {
					recordBO.setRuleTime(record.getRuleStartTm() + "-" + record.getRuleEndTm());
				}
			}
		}
		return reserveRuleConfigBOS;
	}

	@Transactional()
	public Result saveConfig(List<ReserveRuleAddDTO> aParam, List<Long> bParam) {
		List<ReserveRuleConfigPO> aList = BeanConvertorUtils.copyList(aParam, ReserveRuleConfigPO.class);
		//已配置限制最多配置6个
		int dateCount = reserveRuleConfigPOMapper.countByDate(aList.get(0).getRuleDate());
		if (dateCount + aList.size() - bParam.size() > 6) {
			return Result.buildErrorResult("最多配置6个时间段");
		}
		//批量新增并判断时间段重合
		if (aList != null && !aList.isEmpty()) {
			List<ReserveRuleConfigPO> records = reserveRuleConfigPOMapper.getRuleRecordsByDate(aList.get(0).getRuleDate());
			List<Map<String, String>> originList = new ArrayList<>();
			for(ReserveRuleConfigPO record:records) {
				Map<String, String> map1 = new HashMap<>();
				map1.put("start", formatDate(DateFormatUtils.format(record.getRuleDate(),"yyyy-MM-dd") + record.getRuleStartTm()));
				map1.put("end", formatDate(DateFormatUtils.format(record.getRuleDate(),"yyyy-MM-dd") + record.getRuleEndTm()));
				originList.add(map1);
			}
			for(int i=0; i<aList.size(); i++){
				String startTime=DateFormatUtils.format(aList.get(i).getRuleDate(),"yyyy-MM-dd") + " " + aList.get(i).getRuleStartTm();
				String endTime=DateFormatUtils.format(aList.get(i).getRuleDate(),"yyyy-MM-dd") + " " + aList.get(i).getRuleEndTm();
				if(!isNormal(startTime,endTime,originList)){
					aList.remove(i);
				}
			}
			if(aList!=null && !aList.isEmpty()) {
				reserveRuleConfigPOMapper.insertList(aList);
			}
		}
		//批量删除
		if(bParam!=null && !bParam.isEmpty()) {
			reserveRuleConfigPOMapper.deleteList(bParam);
			List<ReserveRecordPO> reserveRecordPOS = reserveRecordPOMapper.selectALL();
			List<ReserveRuleConfigPO> recordsByIds = reserveRuleConfigPOMapper.getRuleRecordsByIds(bParam);
			List<Map<String, String>> mapList = new ArrayList();
			for (ReserveRecordPO recordPO : reserveRecordPOS) {
				Map<String, String> map = new HashMap();
				String[] split = recordPO.getReserveTime().split("-");
				String startTime = DateFormatUtils.format(recordPO.getReserveDate(), "yyyy-MM-dd") + split[0];
				String endTime = DateFormatUtils.format(recordPO.getReserveDate(), "yyyy-MM-dd") + split[1];
				map.put("start", formatDate(startTime));
				map.put("end", formatDate(endTime));
				mapList.add(map);
			}
			for (ReserveRuleConfigPO record : recordsByIds) {
				String startTime = DateFormatUtils.format(record.getRuleDate(), "yyyy-MM-dd") + " " + record.getRuleStartTm();
				String endTime = DateFormatUtils.format(record.getRuleDate(), "yyyy-MM-dd") + " " + record.getRuleEndTm();
				if (!isNormal(startTime, endTime, mapList)) {
					GlobalExceptionHandler e = new GlobalExceptionHandler();
					Exception ex = new Exception("事务回滚");
					//throw ex;
					return e.exceptionHandler(ex);
				}
			}
		}
		return Result.buildSuccessResult();
	}
}
