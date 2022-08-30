package com.cf.uip.facade.facade;

import com.cf.support.result.Result;
import com.cf.uip.facade.bo.UserLoginBO;

public interface UserFacade {

    Result<UserLoginBO> loginByCode(String code);

}
