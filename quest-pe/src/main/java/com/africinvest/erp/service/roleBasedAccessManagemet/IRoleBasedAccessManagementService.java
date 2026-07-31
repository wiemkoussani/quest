package com.africinvest.erp.service.roleBasedAccessManagemet;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.dto.configuration.AccessConfigurationUserVariationDto;
import com.africinvest.erp.dto.configuration.AccessManagementParametersDto;
import com.africinvest.erp.dto.configuration.AuthorizedUsersByOperationDto;
import com.africinvest.erp.dto.userManagement.RoleDto;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IRoleBasedAccessManagementService {

  AuthorizedUsersByOperationDto extractAuthorizedUsersByOperation(AuthorizedUsersByOperationDto dto,
                                                                  Long... dynamicConfigurationId);

  AccessManagementParametersDto getParameters();

  void generateDynamicFundTeamOnCreation(Fund fund);

  void generateDynamicDealTeamOnCreation(Deal deal);

  AccessConfigurationUserVariationDto extractUserVariationBetweenConfiguration(
      List<AuthorizedUsersByOperationDto> configurations);

  List<RoleDto> getAllDynamicRoles();

  RoleDto getRelatedDynamicRole(Long id);

  boolean hasEntityAccessByOperation(Long entityId, OperationTypeEnum operationType);

  boolean hasDealAccessByOperation(Long dealId, OperationTypeEnum operationType);

  void migrateConfigurations();

  void migrateDocumentConfigurations();

  void updateGeneratedRole(DynamicRoleBasedAccessConfiguration dynamicRoleBasedAccessConfiguration,
                           String name);

  void generateAfricinvestEntityDynamicRoleBasedConfiguration(AfricinvestEntity entity);

  @Transactional
  void addDynamicRoleToOldInvestorsAndCompanies();
}
