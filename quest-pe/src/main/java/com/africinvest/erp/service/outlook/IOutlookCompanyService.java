package com.africinvest.erp.service.outlook;

import com.africinvest.erp.dto.company.CompanyShortNameDto;
import com.africinvest.erp.dto.company.CompanySummaryDto;
import com.africinvest.erp.dto.company.MeetingDto;
import com.africinvest.erp.dto.company.OutlookCompanySummaryParametersDto;
import com.africinvest.erp.exception.GlobalFundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;

import java.util.List;

public interface IOutlookCompanyService {

  public OutlookCompanySummaryParametersDto getCompanyParameters();

  public CompanySummaryDto saveCompany(CompanySummaryDto company)
      throws WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException;

  public List<CompanyShortNameDto> getCompaniesInPortfolio();

  public List<MeetingDto> findMeetingsCompanies();

}
