package com.africinvest.migration.partitions.bloc1_7;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.service.Deliverables.IMetricsAllocationRulesService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_20_2__addCompanyToOldInvestor extends BaseJavaMigration {

  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);
  private final InvestorRepository investorRepository = SpringUtility.getBean(
      InvestorRepository.class);
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class);
  private final IMetricsAllocationRulesService metricsAllocationRulesService = SpringUtility.getBean(
      IMetricsAllocationRulesService.class);

  private final IRoleBasedAccessManagementService roleBasedAccessManagementService = SpringUtility.getBean(
      IRoleBasedAccessManagementService.class);


  @Override
  public void migrate(Context context) throws Exception {
    List<Investor> investors = investorRepository.findAll();
    investors.forEach(investor -> {
      Company company = new Company();
      company.setName(investor.getInstitutionName());
      company.setShortName(investor.getShortName());
      company.setCategory(AfricinvestEntityCategoryEnum.INVESTOR);
      if (investor.getFullAddress() != null) {
        company.setFullAddress(investor.getFullAddress());
      }
      if (investor.getInvestorOwner() != null) {
        company.setCompanyOwner(investor.getInvestorOwner());
      }
      investor.setInvestorEntityType(AfricinvestEntityEnumType.COMPANY);
      Company savedCompany = companyRepository.save(company);
      investor.setInvestorEntity(savedCompany.getSummary());
      investorRepository.save(investor);
      roleBasedAccessManagementService.generateAfricinvestEntityDynamicRoleBasedConfiguration(
          savedCompany);
      metricsAllocationRulesService.applyTemplateAllocationRules(company);
    });
    africinvestEntitySummaryRepository.updateAESummaryTypeAndCategoryByType(
        AfricinvestEntityEnumType.COMPANY, AfricinvestEntityCategoryEnum.INVESTOR,
        AfricinvestEntityEnumType.INVESTOR);
  }
}
