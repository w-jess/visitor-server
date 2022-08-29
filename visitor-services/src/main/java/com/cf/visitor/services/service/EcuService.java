package com.cf.visitor.services.service;

import com.cf.support.result.Result;
import com.cf.support.utils.IdWorkUtil;
import com.cf.visitor.dao.mapper.EcuPOMapper;
import com.cf.visitor.dao.po.EcuItemsPO;
import com.cf.visitor.dao.po.EcuPO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * Ecu业务service处理，仅调用同类业务dao，不可调用facade
 *
 * @author weihui
 * @date 2022/5/26
 */
@Slf4j
@Service
public class EcuService {

    @Resource
    private EcuPOMapper ecuPOMapper;

    public Result save(EcuPO ecu, List<EcuItemsPO> ecuItems) {
        Long ecuId = IdWorkUtil.nextId();
        ecu.setVinEcuId(ecuId);
        ecuPOMapper.insertSelective(ecu);

        return Result.buildSuccessResult();
    }

}
