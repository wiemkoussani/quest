package com.africinvest.erp.service.spv;

public interface ISPVCheckService {

  Boolean checkShortNameExistence(String shortName);

  Boolean checkLegalNameExistence(String legalName);
}
