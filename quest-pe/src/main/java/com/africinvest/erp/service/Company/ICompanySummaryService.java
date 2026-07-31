package com.africinvest.erp.service.Company;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.dto.CompanySummaryFilterDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanySummaryDto;
import com.africinvest.erp.dto.company.CompanySummaryGridDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.followUp.FollowUpDto;

import com.africinvest.erp.exception.GlobalFundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.dto.company.CompanyAgentDto;
import com.africinvest.erp.dto.company.CompanyAgentFilterCriteria;
import com.africinvest.erp.dto.fund.ActionAgentDto;
import com.africinvest.erp.views.CompanyView;
import java.util.Date;
import java.util.List;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;

public interface ICompanySummaryService {

  @Transactional
  CompanySummaryDto saveCompanySummary(CompanySummaryDto dto)
      throws WorkflowDefinitionNotFoundException, IllegalStatementException, GlobalFundException;

  ResultListWrapper<CompanyView> getCompanySummaryList(String category, String type, CompanySummaryFilterDto filter, PageRequest page,
      SpecificationConfig specificationConfig);

  List<CompanyView> getAllAccessibleCompanies();

  List<CompanySummaryGridDto> getAllCompanySummaryList(String category, String type, CompanySummaryFilterDto filter,
                                                       SpecificationConfig specificationConfig);

  public void saveCompanyDynamicLinks(Company savedCompany);

  List<CompanyAgentDto> getCompanyAgentList(
      CompanyAgentFilterCriteria filter);

  List<CompanySummaryGridDto> getCompaniesByCountries(List<String> countries);

  List<CompanySummaryGridDto> getCompaniesByOffices(List<String> officeNames);

  List<CompanySummaryGridDto> getCompaniesByLinkedEntities(List<String> entityNames);

  List<CompanySummaryGridDto> getCompaniesByOwners(List<String> ownerNames);

  List<CompanyAgentDto> getCompanyAgentListByAnyCriteria(CompanyAgentFilterCriteria filter);

    List<DocumentDto> getCompanyDocumentsByCompanyName(String companyName);


  List<ActionAgentDto> getCompanyActions(String companyName);
  List<ActionAgentDto> getCompanyActionsByDate(String companyName, Date actionDate);

    List<FollowUpDto> getCompanyFollowUps(String companyName);

}
