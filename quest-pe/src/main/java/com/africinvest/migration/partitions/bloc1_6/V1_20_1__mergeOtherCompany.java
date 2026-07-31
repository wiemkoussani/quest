package com.africinvest.migration.partitions.bloc1_6;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.OtherCompanyRepository;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_20_1__mergeOtherCompany extends BaseJavaMigration {

  private final OtherCompanyRepository otherCompanyRepository = SpringUtility.getBean(
      OtherCompanyRepository.class);
  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class);
  private final IRoleBasedAccessManagementService roleBasedAccessManagementService = SpringUtility.getBean(
      IRoleBasedAccessManagementService.class);

  @Override
  public void migrate(Context context) throws Exception {
    otherCompanyRepository.findByActiveTrue().forEach(otherCompany -> {
      Location country =
          (otherCompany.getCountries() != null && otherCompany.getCountries().size() > 0)
              ? otherCompany.getCountries().get(0) : null;
      otherCompanyRepository.deleteById(otherCompany.getId());
      Company newCompany = companyRepository.save(
          new Company(otherCompany.getId(), otherCompany.getName(), otherCompany.isActive(),
              AfricinvestEntityCategoryEnum.OTHER,
              new Address(otherCompany.getAddress(), country), otherCompany.getType(),
              otherCompany.getParentGroup(), otherCompany.getInfo(), null));
      CompanyDynamicStatusEnum companyStatus = newCompany.getDynamicCompanyStatus();
      if (companyStatus != null) {
        newCompany.setEntitySubType(companyStatus.toString());
      }
      companyRepository.updateCompanyId(otherCompany.getId(), newCompany.getId());
      roleBasedAccessManagementService.generateAfricinvestEntityDynamicRoleBasedConfiguration(
          companyRepository.findById(otherCompany.getId()).get());
    });
    africinvestEntitySummaryRepository.updateAESummaryTypeAndCategoryByType(
        AfricinvestEntityEnumType.COMPANY, AfricinvestEntityCategoryEnum.OTHER,
        AfricinvestEntityEnumType.OTHER_COMPANY);
  }
}
