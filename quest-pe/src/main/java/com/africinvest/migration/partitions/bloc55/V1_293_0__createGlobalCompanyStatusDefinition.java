package com.africinvest.migration.partitions.bloc55;

import com.africinvest.erp.domain.workflow.CompanyStatusConfig;
import com.africinvest.erp.domain.workflow.CompanyStatusDefinition;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.enumerations.DealCardinalityEnum;
import com.africinvest.erp.repository.workflow.CompanyStatusConfigRepository;
import com.africinvest.erp.repository.workflow.CompanyStatusDefinitionRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Date;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_293_0__createGlobalCompanyStatusDefinition extends BaseJavaMigration {


  private final CompanyStatusDefinitionRepository companyStatusDefinitionRepository = SpringUtility.getBean(
      CompanyStatusDefinitionRepository.class);
  private final CompanyStatusConfigRepository companyStatusConfigRepository = SpringUtility.getBean(
      CompanyStatusConfigRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    CompanyStatusDefinition companyStatusDefinition = new CompanyStatusDefinition();
    companyStatusDefinition.setCreationDate(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24));
    companyStatusDefinition.getCompanyStatusConfigList().add(generateCompanyStatusConfig(CompanyDynamicStatusEnum.IDENTIFIED));
    companyStatusDefinition.getCompanyStatusConfigList().add(generateCompanyStatusConfig(CompanyDynamicStatusEnum.IN_PORTFOLIO));
    companyStatusDefinition.getCompanyStatusConfigList().add(generateCompanyStatusConfig(CompanyDynamicStatusEnum.PIPELINE));
    companyStatusDefinition.getCompanyStatusConfigList().add(generateCompanyStatusConfig(CompanyDynamicStatusEnum.EXITED));
    companyStatusConfigRepository.saveAll(companyStatusDefinition.getCompanyStatusConfigList());
    companyStatusDefinitionRepository.save(companyStatusDefinition);
  }

  public CompanyStatusConfig generateCompanyStatusConfig(CompanyDynamicStatusEnum companyDynamicStatusEnum) {
    CompanyStatusConfig companyStatusConfig = new CompanyStatusConfig();
    companyStatusConfig.setCompanyStatus(companyDynamicStatusEnum);
    companyStatusConfig.setDealCardinality(DealCardinalityEnum.ALL);
    return companyStatusConfig;
  }
}
