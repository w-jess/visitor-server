package com.cf.visitor.api.request;

import com.cf.support.result.PageRequest;
import lombok.Data;

@Data
public class ReserveReq extends PageRequest {
    private Long reserveRecordId;

    private Long userId;
}
