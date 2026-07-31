package com.africinvest.migration.partitions.bloc16;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.rbac.DynamicRoleBasedAccessConfigurationRepository;
import com.africinvest.erp.repository.rbac.RoleBasedAccessConfigurationRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_141_0__addAcessRightesForInvestor extends
    BaseJavaMigration {

  private final InvestorRepository investorRepository = SpringUtility.getBean(
      InvestorRepository.class);
  private final DynamicRoleBasedAccessConfigurationRepository dynamicRoleBasedAccessConfigurationRepository = SpringUtility.getBean(
      DynamicRoleBasedAccessConfigurationRepository.class);
  private final RoleBasedAccessConfigurationRepository roleBasedAccessConfigurationRepository = SpringUtility.getBean(
      RoleBasedAccessConfigurationRepository.class);

  private final IUserManagementService userManagementService = SpringUtility.getBean(
      IUserManagementService.class);


  @Override
  public void migrate(Context context) throws Exception {
    String client = userManagementService.getClient();
    if (client.equals("redmed")) {
      Investor abbInvestor = investorRepository.getInvestorByShortName("ABB");
      DynamicRoleBasedAccessConfiguration lastDynamicRoleBasedAccessConfiguration = dynamicRoleBasedAccessConfigurationRepository.findDynamicRoleBasedAccessConfigurationByRelatedTo(
          abbInvestor);
      if (lastDynamicRoleBasedAccessConfiguration == null) {
        lastDynamicRoleBasedAccessConfiguration = new DynamicRoleBasedAccessConfiguration();
      }
      lastDynamicRoleBasedAccessConfiguration.setRelatedTo(abbInvestor);

      lastDynamicRoleBasedAccessConfiguration = dynamicRoleBasedAccessConfigurationRepository.save(
          lastDynamicRoleBasedAccessConfiguration);

      RoleBasedAccessConfiguration viewRoleBasedAccessConfiguration = new RoleBasedAccessConfiguration();
      RoleBasedAccessConfiguration updateRoleBasedAccessConfiguration = new RoleBasedAccessConfiguration();
      RoleBasedAccessConfiguration viewContactRoleBasedAccessConfiguration = new RoleBasedAccessConfiguration();

      viewRoleBasedAccessConfiguration.setRelatedConfiguration(
          lastDynamicRoleBasedAccessConfiguration);
      updateRoleBasedAccessConfiguration.setRelatedConfiguration(
          lastDynamicRoleBasedAccessConfiguration);
      viewContactRoleBasedAccessConfiguration.setRelatedConfiguration(
          lastDynamicRoleBasedAccessConfiguration);

      viewRoleBasedAccessConfiguration.setOperation(OperationTypeEnum.VIEW);
      updateRoleBasedAccessConfiguration.setOperation(OperationTypeEnum.UPDATE);
      viewContactRoleBasedAccessConfiguration.setOperation(OperationTypeEnum.VIEW_CONTACTS);

      roleBasedAccessConfigurationRepository.save(viewRoleBasedAccessConfiguration);
      roleBasedAccessConfigurationRepository.save(updateRoleBasedAccessConfiguration);
      roleBasedAccessConfigurationRepository.save(viewContactRoleBasedAccessConfiguration);
    }


  }
}
