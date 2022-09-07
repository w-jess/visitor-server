package com.cf.visitor.services.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cf.support.exception.BusinessException;
import com.cf.support.result.PageResponse;
import com.cf.support.result.Result;
import com.cf.support.utils.BeanConvertorUtils;
import com.cf.uip.facade.bo.ReserveRecordBO;
import com.cf.uip.facade.bo.ReserveRuleConfigBO;
import com.cf.uip.facade.bo.ReserveRuleDateBO;
import com.cf.uip.facade.dto.*;
import com.cf.uip.facade.enums.StateEnum;
import com.cf.visitor.dao.mapper.ReserveRecordPOMapper;
import com.cf.visitor.dao.mapper.ReserveRuleConfigPOMapper;
import com.cf.visitor.dao.po.ReserveRecordPO;
import com.cf.visitor.dao.po.ReserveRuleConfigPO;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

import com.cf.support.utils.CFDateUtils;

@Service
public class AdminReserveService {

	@Resource
	private ReserveRecordPOMapper reserveRecordPOMapper;

	@Resource
	private ReserveRuleConfigPOMapper reserveRuleConfigPOMapper;

	public PageResponse<ReserveRecordBO> pageRecord(ReserveRecDTO param) {
		ReserveRecordPO rs = new ReserveRecordPO();
		BeanConvertorUtils.copy(param, rs);
		Page page = new Page();
		page.setCurrent(param.getPageNo());
		page.setSize(param.getPageSize());
		IPage<ReserveRecordPO> reserveRecords = reserveRecordPOMapper.getReserveRecords(page, rs);
		List<ReserveRecordPO> records = reserveRecords.getRecords();
		List<ReserveRecordBO> reserveRecordBOS = BeanConvertorUtils.copyList(records, ReserveRecordBO.class);
		for (ReserveRecordBO recordBO : reserveRecordBOS) {
			recordBO.setRecTime(DateFormatUtils.format(recordBO.getReserveDate(), "yyyy-MM-dd") + " " + recordBO.getReserveTime());
		}
		return new PageResponse<>(reserveRecordBOS, param.getPageNo(), reserveRecords.getTotal(), param.getPageSize());
	}

	public ReserveRecordBO detailRecord(Long reserveRecordId) {
		ReserveRecordPO record = reserveRecordPOMapper.selectByPrimaryKey(reserveRecordId);
		ReserveRecordBO recordBO = new ReserveRecordBO();
		BeanConvertorUtils.copy(record, recordBO);
		recordBO.setRecTime(DateFormatUtils.format(recordBO.getReserveDate(), "yyyy-MM-dd") + " " + recordBO.getReserveTime());
		return recordBO;
	}

	public Result optRecord(ReserveOptDTO param) {
		ReserveRecordPO rs = new ReserveRecordPO();
		BeanConvertorUtils.copy(param, rs);
		Long id = rs.getReserveRecordId();
		ReserveRecordPO recordPO = reserveRecordPOMapper.selectByPrimaryKey(id);
		if (recordPO == null) {
			return Result.buildErrorResult("该条记录不存在");
		}
		Integer statePO = recordPO.getState();
		Integer state = rs.getState();
		if (statePO == StateEnum.STATE_UNREVIEWED.getCode() && (state == StateEnum.STATE_PASSED.getCode() || state == StateEnum.STATE_REJECTED.getCode())) {
			if (state == StateEnum.STATE_REJECTED.getCode() && (rs.getReason() == null || rs.getReason().isEmpty())) {
				return Result.buildErrorResult("拒绝原因不能为空");
			}
			reserveRecordPOMapper.updateByPrimaryKeySelective(rs);
		} else if (statePO == StateEnum.STATE_PASSED.getCode() && state == StateEnum.STATE_CANCELLED.getCode()) {
			reserveRecordPOMapper.updateByPrimaryKeySelective(rs);
		} else {
			return Result.buildErrorResult("该状态下不能进行该操作");
		}
		return Result.buildSuccessResult();
	}

	public PageResponse<ReserveRuleConfigBO> pageConfig(Long pageNo,Long pageSize) {
		Page page = new Page();
		page.setCurrent(pageNo);
		page.setSize(pageSize);
		IPage<ReserveRuleConfigPO> ruleRecords = reserveRuleConfigPOMapper.getRuleRecords(page);
		List<ReserveRuleConfigPO> records = ruleRecords.getRecords();
		List<ReserveRuleConfigBO> BO = new ArrayList();
		List<ReserveRuleDateBO> tms = new ArrayList();
		Date dt = records.get(0).getRuleDate();
		Integer i = 0;
		for (int t = 0; t < records.size(); t++) {
			ReserveRuleConfigPO record = records.get(t);
			Date date = record.getRuleDate();
			if (!date.equals(dt)) {
				ReserveRuleConfigBO bo = new ReserveRuleConfigBO();
				dt = date;
				bo.setId(++i);
				bo.setRuleDate(dt);
				bo.setDateList(tms);
				BO.add(bo);
				tms = new ArrayList();
			}
			ReserveRuleDateBO tm = new ReserveRuleDateBO();
			BeanConvertorUtils.copy(record, tm);
			tm.setRuleTime(tm.getRuleStartTm() + "-" + tm.getRuleEndTm());
			tms.add(tm);
			if (t == records.size() - 1) {
				ReserveRuleConfigBO bo = new ReserveRuleConfigBO();
				dt = date;
				bo.setId(++i);
				bo.setRuleDate(dt);
				bo.setDateList(tms);
				BO.add(bo);
				tms = new ArrayList();
			}
		}
		return new PageResponse<>(BO, pageNo, ruleRecords.getTotal(), pageSize);
	}

	public List<ReserveRuleDateBO> itemConfig(Date ruleDate) {
		List<ReserveRuleConfigPO> records = reserveRuleConfigPOMapper.getRuleRecordsByDate(ruleDate);
		List<ReserveRuleDateBO> reserveRuleBOS = BeanConvertorUtils.copyList(records, ReserveRuleDateBO.class);
		for (ReserveRuleDateBO reserveBO : reserveRuleBOS) {
			reserveBO.setRuleTime(reserveBO.getRuleStartTm() + "-" + reserveBO.getRuleEndTm());
		}
		return reserveRuleBOS;
	}

	public Result checkConfig(Long reserveRuleConfigId) {
		ReserveRuleConfigPO po = reserveRuleConfigPOMapper.selectByPrimaryKey(reserveRuleConfigId);
		if (po == null) {
			return Result.buildErrorResult("该条记录不存在");
		}
		List<ReserveRecordPO> reserveRecordPOS = reserveRecordPOMapper.selectByDate(po.getRuleDate());
		List<Map<String, String>> mapList = new ArrayList();
		for (ReserveRecordPO recordPO : reserveRecordPOS) {
			Map<String, String> map = new HashMap();
			String[] split = recordPO.getReserveTime().split("-");
			String date = DateFormatUtils.format(recordPO.getReserveDate(), "yyyy-MM-dd");
			String startTime = date + split[0];
			String endTime = date + split[1];
			map.put("start", CFDateUtils.formatDate(startTime));
			map.put("end", CFDateUtils.formatDate(endTime));
			mapList.add(map);
		}
		String date = DateFormatUtils.format(po.getRuleDate(), "yyyy-MM-dd");
		String startTime = date + " " + po.getRuleStartTm();
		String endTime = date + " " + po.getRuleEndTm();
		if (!CFDateUtils.isNormal(startTime, endTime, mapList)) {
			return Result.buildErrorResult("删除的配置中已有预约记录");
		}
		return Result.buildSuccessResult();
	}

	@Transactional
	public Result saveConfig(Date ruleDate, List<ReserveRuleAddDTO> listDTO) {
		List<ReserveRuleConfigPO> poList = BeanConvertorUtils.copyList(listDTO, ReserveRuleConfigPO.class);
		if (poList.size() > 6) {
			return Result.buildErrorResult("一天最多配置6个时间段");
		}
		List<Long> deleteList = reserveRuleConfigPOMapper.getIdsByDate(ruleDate);
		List<ReserveRuleConfigPO> addList = new ArrayList();
		for (ReserveRuleConfigPO po : poList) {
			Long id = po.getReserveRuleConfigId();
			if (deleteList.contains(id)) {
				deleteList.remove(id);
			} else {
				po.setRuleDate(ruleDate);
				addList.add(po);
			}
		}
		//批量删除并判断能否删除
		if (deleteList != null && !deleteList.isEmpty()) {
			List<ReserveRecordPO> reserveRecordPOS = reserveRecordPOMapper.selectByDate(ruleDate);
			List<ReserveRuleConfigPO> recordsByIds = reserveRuleConfigPOMapper.getRuleRecordsByIds(deleteList);
			List<Map<String, String>> mapList = new ArrayList();
			for (ReserveRecordPO recordPO : reserveRecordPOS) {
				Map<String, String> map = new HashMap();
				String[] split = recordPO.getReserveTime().split("-");
				String date = DateFormatUtils.format(recordPO.getReserveDate(), "yyyy-MM-dd");
				String startTime = date + split[0];
				String endTime = date + split[1];
				map.put("start", CFDateUtils.formatDate(startTime));
				map.put("end", CFDateUtils.formatDate(endTime));
				mapList.add(map);
			}
			for (ReserveRuleConfigPO record : recordsByIds) {
				String date = DateFormatUtils.format(record.getRuleDate(), "yyyy-MM-dd");
				String startTime = date + " " + record.getRuleStartTm();
				String endTime = date + " " + record.getRuleEndTm();
				if (!CFDateUtils.isNormal(startTime, endTime, mapList)) {
					return Result.buildErrorResult("删除的配置中已有预约记录");
				}
			}
			reserveRuleConfigPOMapper.deleteList(deleteList);
		}
		//批量新增并判断时间段重合
		if (addList != null && !addList.isEmpty()) {
			List<ReserveRuleConfigPO> records = reserveRuleConfigPOMapper.getRuleRecordsByDate(addList.get(0).getRuleDate());
			List<Map<String, String>> originList = new ArrayList<>();
			for (ReserveRuleConfigPO record : records) {
				Map<String, String> map = new HashMap<>();
				map.put("start", CFDateUtils.formatDate(DateFormatUtils.format(record.getRuleDate(), "yyyy-MM-dd") + record.getRuleStartTm()));
				map.put("end", CFDateUtils.formatDate(DateFormatUtils.format(record.getRuleDate(), "yyyy-MM-dd") + record.getRuleEndTm()));
				originList.add(map);
			}
			for (ReserveRuleConfigPO po : addList) {
				String startTime = DateFormatUtils.format(po.getRuleDate(), "yyyy-MM-dd") + " " + po.getRuleStartTm();
				String endTime = DateFormatUtils.format(po.getRuleDate(), "yyyy-MM-dd") + " " + po.getRuleEndTm();
				if (!CFDateUtils.isNormal(startTime, endTime, originList)) {
					throw new BusinessException("新增配置时间段有重合");
				}
			}
			reserveRuleConfigPOMapper.insertList(addList);
		}
		return Result.buildSuccessResult();
	}
}
