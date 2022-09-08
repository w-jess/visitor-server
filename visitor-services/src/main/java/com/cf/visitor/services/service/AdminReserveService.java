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
import com.cf.uip.facade.enums.OptEnum;
import com.cf.uip.facade.enums.StateEnum;
import com.cf.uip.facade.enums.OptTipsEnum;
import com.cf.uip.facade.enums.TypeEnum;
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

	public ReserveRecordBO detailRecord(Long reserveRecordId) {
		ReserveRecordPO recordPO = reserveRecordPOMapper.selectByPrimaryKey(reserveRecordId);
		ReserveRecordBO recordBO = new ReserveRecordBO();
		BeanConvertorUtils.copy(recordPO, recordBO);
		recordBO.setRecTime(DateFormatUtils.format(recordBO.getReserveDate(), "yyyy-MM-dd") + " " + recordBO.getReserveTime());
		return recordBO;
	}

	public Result optRecord(ReserveOptDTO param) {
		ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
		BeanConvertorUtils.copy(param, reserveRecordPO);
		Long id = reserveRecordPO.getReserveRecordId();
		ReserveRecordPO recordPO = reserveRecordPOMapper.selectByPrimaryKey(id);
		if (recordPO == null) {
			return Result.buildErrorResult(OptTipsEnum.NO_EXISTENT.getMsg());
		}
		Integer statePO = recordPO.getState();
		Integer state = reserveRecordPO.getState();
		if (statePO == StateEnum.STATE_UNREVIEWED.getCode()) {
			if (state == StateEnum.STATE_PASSED.getCode()) {
				reserveRecordPOMapper.updateByPrimaryKeySelective(reserveRecordPO);
			} else if (state == StateEnum.STATE_REJECTED.getCode()) {
				if (reserveRecordPO.getReason() == null || reserveRecordPO.getReason().isEmpty()) {
					return Result.buildErrorResult(OptTipsEnum.NO_REASON.getMsg());
				} else {
					reserveRecordPOMapper.updateByPrimaryKeySelective(reserveRecordPO);
				}
			} else {
				return Result.buildErrorResult(OptTipsEnum.UNREVIEWED_TIPS.getMsg());
			}
		} else if (statePO == StateEnum.STATE_PASSED.getCode()) {
			if (state == StateEnum.STATE_CANCELLED.getCode()) {
				reserveRecordPOMapper.updateByPrimaryKeySelective(reserveRecordPO);
			} else {
				return Result.buildErrorResult(OptTipsEnum.PASSED_TIPS.getMsg());
			}
		} else {
			return Result.buildErrorResult(OptTipsEnum.ELSE_TIPS.getMsg());
		}
		return Result.buildSuccessResult();
	}

	public PageResponse<ReserveRuleConfigBO> pageConfig(Long pageNo,Long pageSize) {
		Page page = new Page();
		page.setCurrent(pageNo);
		page.setSize(pageSize);
		IPage<ReserveRuleConfigPO> ruleRecords = reserveRuleConfigPOMapper.getRuleRecords(page);
		List<ReserveRuleConfigPO> records = ruleRecords.getRecords();
		List<ReserveRuleConfigBO> configList = new ArrayList();
		List<ReserveRuleDateBO> dateList = new ArrayList();
		for (int t = 0; t < records.size(); t++) {
			ReserveRuleConfigPO record = records.get(t);
			Date date = record.getRuleDate();
			ReserveRuleDateBO dateBO = new ReserveRuleDateBO();
			BeanConvertorUtils.copy(record, dateBO);
			dateBO.setRuleTime(dateBO.getRuleStartTm() + "-" + dateBO.getRuleEndTm());
			dateList.add(dateBO);
			if (t == records.size() - 1 || !date.equals(records.get(t + 1).getRuleDate())) {
				ReserveRuleConfigBO bo = new ReserveRuleConfigBO();
				bo.setRuleDate(date);
				bo.setDateList(dateList);
				configList.add(bo);
				dateList = new ArrayList();
			}
		}
		return new PageResponse<>(configList, pageNo, ruleRecords.getTotal(), pageSize);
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
		if (listDTO.size() > 6) {
			return Result.buildErrorResult("一天最多配置6个时间段");
		}
		List<ReserveRuleConfigPO> addList = new ArrayList();
		List<ReserveRuleConfigPO> updateList = new ArrayList();
		String date = DateFormatUtils.format(ruleDate, "yyyy-MM-dd");

		for (ReserveRuleAddDTO DTO : listDTO) {
			ReserveRuleConfigPO ruleConfigPO = new ReserveRuleConfigPO();
			BeanConvertorUtils.copy(DTO, ruleConfigPO);
			ruleConfigPO.setRuleDate(ruleDate);
			if (DTO.getOptId() == OptEnum.ADD_OPT.getIndex()) {
				addList.add(ruleConfigPO);
			} else if (DTO.getOptId() == OptEnum.UPDATE_OPT.getIndex()) {
				updateList.add(ruleConfigPO);
			}
		}

		List<ReserveRuleConfigPO> poList = BeanConvertorUtils.copyList(listDTO, ReserveRuleConfigPO.class);
		List<Long> deleteList = reserveRuleConfigPOMapper.getIdsByDate(ruleDate);
		for (ReserveRuleConfigPO po : poList) {
			Long id = po.getReserveRuleConfigId();
			if (deleteList.contains(id)) {
				deleteList.remove(id);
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
				String startTime = date + split[0];
				String endTime = date + split[1];
				map.put("start", CFDateUtils.formatDate(startTime));
				map.put("end", CFDateUtils.formatDate(endTime));
				mapList.add(map);
			}
			for (ReserveRuleConfigPO record : recordsByIds) {
				String startTime = date + " " + record.getRuleStartTm();
				String endTime = date + " " + record.getRuleEndTm();
				if (!CFDateUtils.isNormal(startTime, endTime, mapList)) {
					return Result.buildErrorResult("删除的配置中已有预约记录");
				}
			}
			reserveRuleConfigPOMapper.deleteList(deleteList);
		}
		//批量修改操作
		if (updateList != null && !updateList.isEmpty()) {
			ReserveRecordPO reserveRecordPO = new ReserveRecordPO();
			reserveRecordPO.setReserveDate(ruleDate);
			reserveRecordPO.setType(TypeEnum.TYPE_PERSONAL.getCode());
			reserveRecordPO.setState(StateEnum.STATE_CANCELLED.getCode());
			List<ReserveRecordPO> recordPOS = reserveRecordPOMapper.selectBySelective(reserveRecordPO);
			List<Map<String, String>> mapList = new ArrayList();
			for (ReserveRecordPO recordPO : recordPOS) {
				Map<String, String> map = new HashMap();
				String[] split = recordPO.getReserveTime().split("-");
				String startTime = date + split[0];
				String endTime = date + split[1];
				map.put("start", CFDateUtils.formatDate(startTime));
				map.put("end", CFDateUtils.formatDate(endTime));
				mapList.add(map);
			}
			for (ReserveRuleConfigPO updatePO : updateList) {
				String startTime = date + " " + updatePO.getRuleStartTm();
				String endTime = date + " " + updatePO.getRuleEndTm();
				if (!CFDateUtils.isNormal(startTime, endTime, mapList)) {
					throw new BusinessException("修改配置与预约记录有冲突");
				}
			}
			reserveRuleConfigPOMapper.updateRecords(updateList);
		}

		//批量新增并判断时间段重合
		if (addList != null && !addList.isEmpty()) {
			List<ReserveRuleConfigPO> records = reserveRuleConfigPOMapper.getRuleRecordsByDate(ruleDate);
			List<Map<String, String>> mapList = new ArrayList<>();
			for (ReserveRuleConfigPO record : records) {
				Map<String, String> map = new HashMap<>();
				map.put("start", CFDateUtils.formatDate(date + record.getRuleStartTm()));
				map.put("end", CFDateUtils.formatDate(date + record.getRuleEndTm()));
				mapList.add(map);
			}
			for (ReserveRuleConfigPO addPO : addList) {
				String startTime = date + " " + addPO.getRuleStartTm();
				String endTime = date + " " + addPO.getRuleEndTm();
				if (!CFDateUtils.isNormal(startTime, endTime, mapList)) {
					throw new BusinessException("新增配置时间段有重合");
				}
			}
			reserveRuleConfigPOMapper.insertList(addList);
		}
		return Result.buildSuccessResult();
	}
}
