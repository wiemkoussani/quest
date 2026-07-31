package com.africinvest.erp.service.dealAndCompanyOpportunity;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.task.StatusHistoryDto;

import java.util.List;
import java.util.Map;

public interface ICompanyOpportunityService {

  ResultListWrapper<CompanyDetailsDto> getCompanyOpportunityBySicarCompany(int page, int itemPerPage);

  List<StatusHistoryDto> getCompanyOpportunityStatusHistory(Long companyId);

  Boolean checkNameExistence(String companyName);

  Boolean checkShortNameExistence(String companyName);

  Boolean checkCompanyOpportunityIdExistence(String companyId);

  Map<String, Boolean> checkNameOrShortNameExistence(Object companyNameShortName);

  List<CompanyDetailsDto> getCompaniesOpportunityByWord(String word);

}
