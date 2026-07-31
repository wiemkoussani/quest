package com.africinvest.erp.service.Company;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.dto.CompanyFilterDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.*;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.dashboard.DashboardCompanyDto;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;

public interface ICompanyService {

  public ResultListWrapper<DashboardCompanyDto> getDashboardCompany(int pageNumber, int itemPerPage,
      int param);

  @Transactional
  ResultListWrapper<CompanyGridDto> getCompanyPage(PageRequest page,
      SpecificationConfig specificationConfig);

  CompanyDetailsDto saveCompany(CompanyDto company);

  CompanyDetailsDto getCompany(Long id, Integer revisionId);


  CompanyNameDto getCompanyName(Long id) ;

  void setCompanyKeyDate()
      throws NoSuchMethodException, InvocationTargetException, IllegalAccessException;

  void remove(Long companyId);


  ResultListWrapper<CompanyGridDto> getSuggestionsForMetricsMonitoring(CompanyFilterDto filter,
      PageRequest pageRequest);


  void createRelatedEntitiesFromCompany(Company company, CompanySummaryDto dto);


  List<CompanyShortNameDto> findCompaniesByCategory();

  Company findCompanyByEntityIdAndRevisionId(Boolean throughDeal, Long entityId, Integer revisionId);


  CompanyClosingDateDto saveCompanyClosingDate(Long companyId,
      CompanyClosingDateDto companyClosingDateDto);

  Company extractCompany(boolean fromDeal, Long entityId);


  ParameterDto getCompanyType(Long id);

  List<CompanyNameDto> getCompanyByName(String name);

  CompanyGroupIndustryDto getCompanyGroupIndustry(Long id);

  List<String> getAllCompanySectors() ;

  CompanyAgentDto getCompanyAgentDetails(String companyName);

  CompanyAgentFinancialHighlights getCompanyAgentFinancials(String companyName);

  List<String> getAllCompanyNamesForModel();
}
