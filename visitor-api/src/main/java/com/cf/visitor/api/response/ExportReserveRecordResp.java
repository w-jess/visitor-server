package com.cf.visitor.api.response;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class ExportReserveRecordResp {
    @Excel(name = "类型", orderNum = "1")
    private String type;

    @Excel(name = "来访者姓名/联系人姓名", orderNum = "2")
    private String name;

    @Excel(name = "参观时间", orderNum = "3")
    private String recTime;

    @Excel(name = "手机号/联系人电话", orderNum = "4")
    private String tel;

    @Excel(name = "人数", orderNum = "5")
    private Integer recNumber;

    @Excel(name = "来访单位", orderNum = "6")
    private String recBusiness;

}
