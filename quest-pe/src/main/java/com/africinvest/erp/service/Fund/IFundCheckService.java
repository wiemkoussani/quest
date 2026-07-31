package com.africinvest.erp.service.Fund;

public interface IFundCheckService {

  Boolean checkFundExistance(Long fundId);

  Boolean isFundOwnerUpdatable(Long fundId);

  Boolean checkUpdateOperationAccessForCurrentUser(Long fundId);

  Boolean checkShortNameExistence(String shortName);


  Boolean checkNameExistence(String name);

}
