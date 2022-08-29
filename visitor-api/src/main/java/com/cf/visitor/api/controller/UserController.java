package com.cf.visitor.api.controller;


import com.alibaba.fastjson.JSON;
import com.cf.support.result.Result;
import com.cf.support.utils.BeanConvertorUtils;
import com.cf.visitor.api.request.AddEcuReq;
import com.cf.visitor.dao.po.EcuItemsPO;
import com.cf.visitor.dao.po.EcuPO;
import com.cf.visitor.services.service.EcuService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

/**
 * ecu接口
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private EcuService ecuService;

    @ApiOperation(value = "新增ECU零部件接口", notes = "新增ECU零部件接口")
    @PostMapping("/add")
    public Result addEcu(@Valid @RequestBody AddEcuReq param, HttpServletRequest httpServletRequest) {

        log.info("addEcu,params={}", JSON.toJSON(param));

        EcuPO ecuPO = new EcuPO();
        BeanConvertorUtils.copy(param, ecuPO);

        List<EcuItemsPO> ecuItems = BeanConvertorUtils.copyList(param.getEcuItems(), EcuItemsPO.class);
        Result result = ecuService.save(ecuPO, ecuItems);
        log.info("addEcu,result={}", JSON.toJSON(result));
        return result;
    }
}
