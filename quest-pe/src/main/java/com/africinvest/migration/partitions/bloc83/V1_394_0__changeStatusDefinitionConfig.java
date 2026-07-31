package com.africinvest.migration.partitions.bloc83;

import com.africinvest.erp.domain.workflow.CompanyStatusConfig;
import com.africinvest.erp.domain.workflow.CompanyStatusDefinition;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.enumerations.DealCardinalityEnum;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.repository.workflow.CompanyStatusConfigRepository;
import com.africinvest.erp.repository.workflow.CompanyStatusDefinitionRepository;
import com.africinvest.erp.service.Deal.IDynamicDealLifeCycleService;
import com.africinvest.migration.SpringUtility;
import java.util.Date;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_394_0__changeStatusDefinitionConfig extends BaseJavaMigration {

  private final IDynamicDealLifeCycleService dynamicDealLifeCycleService = SpringUtility.getBean(
      IDynamicDealLifeCycleService.class);

  private final CompanyStatusDefinitionRepository companyStatusDefinitionRepository = SpringUtility.getBean(
      CompanyStatusDefinitionRepository.class);
  private final CompanyStatusConfigRepository companyStatusConfigRepository = SpringUtility.getBean(
      CompanyStatusConfigRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    companyStatusDefinitionRepository.deleteAll();

    CompanyStatusDefinition companyStatusDefinition = new CompanyStatusDefinition();
    companyStatusDefinition.setDefaultStatus(CompanyDynamicStatusEnum.IDENTIFIED);
    companyStatusDefinition.setCreationDate(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24));
    companyStatusDefinition.getCompanyStatusConfigList().add(generateInPortfolioConfig());
    companyStatusDefinition.getCompanyStatusConfigList().add(generatePipelineConfig());
    companyStatusDefinition.getCompanyStatusConfigList().add(generateExitedConfig());

    companyStatusConfigRepository.saveAll(companyStatusDefinition.getCompanyStatusConfigList());
    companyStatusDefinitionRepository.save(companyStatusDefinition);
  }

  public CompanyStatusConfig generateInPortfolioConfig() {
    CompanyStatusConfig companyStatusConfig = new CompanyStatusConfig();
    companyStatusConfig.setCompanyStatus(CompanyDynamicStatusEnum.IN_PORTFOLIO);
    companyStatusConfig.setDealCardinality(DealCardinalityEnum.ONE);
    companyStatusConfig.getStatusTypes().add(DealStatusEnum.IN_PORTFOLIO);
    companyStatusConfig.setPriority(0);
    return companyStatusConfig;
  }

  public CompanyStatusConfig generatePipelineConfig() {
    CompanyStatusConfig companyStatusConfig = new CompanyStatusConfig();
    companyStatusConfig.setCompanyStatus(CompanyDynamicStatusEnum.PIPELINE);
    companyStatusConfig.setDealCardinality(DealCardinalityEnum.ALL);
    companyStatusConfig.getStatusTypes().add(DealStatusEnum.PIPELINE);
    companyStatusConfig.setPriority(1);
    return companyStatusConfig;
  }

  public CompanyStatusConfig generateExitedConfig() {
    CompanyStatusConfig companyStatusConfig = new CompanyStatusConfig();
    companyStatusConfig.setCompanyStatus(CompanyDynamicStatusEnum.EXITED);
    companyStatusConfig.setDealCardinality(DealCardinalityEnum.ALL);
    companyStatusConfig.getStatusTypes().add(DealStatusEnum.EXITED);
    companyStatusConfig.setPriority(2);
    return companyStatusConfig;
  }


}
