package com.africinvest.erp.service.Company;

import com.africinvest.utils.EntityJointsValidationResult;

import java.util.Map;

public interface ICompanyCheckService {
  public Boolean checkShortNameExistence(String companyShortName);

  Boolean checkIsInvestorOrSicarType(String companyShortName, String companyName);

  Map<String, Boolean> checkNameOrShortNameExistence(Object companyNameShortName);

  Boolean checkNameExistence(String companyName);

  EntityJointsValidationResult checkDeleteCompanyByCategory(Long companyId);


  public Boolean checkUpdateOperationAccessForCurrentUser(Long companyId);

  public Boolean checkOwner(Long companyId);

  Boolean checkCompanyIdExistence(String companyId);


}
