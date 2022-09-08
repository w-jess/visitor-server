package com.cf.uip.facade.bo;


import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * {
 * dateStr: "2022-9-8",
 * reserveDate: 1662652800000,
 * children: [{
 * text: "9:00-10:00",
 * value: "2022-9-9  9:00-10:00"
 * },
 * {
 * text: "10:30-11:30",
 * value: "2022-9-9 10:30-11:30"
 * }
 * ]
 * },
 */
@Data
public class ReserveValidDateBO {
    private String dateStr;
    private Date reserveDate;
    private List<ReserveValidTimeBO> children;
}
