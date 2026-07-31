package com.africinvest.erp.service.accessRights;

import com.africinvest.erp.domain.accessRights.DefaultPermissionType;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.formBuilder.CustomSection;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.dto.accessRights.PrivilegeDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.transaction.annotation.Transactional;

public interface IAccessRightsDefaultService {

  Set<Long> getPermittedEntitiesOwnersIds(Long id, AccessRightsModuleEnum module, Long level);

  List<DefaultPermissionType> getPermissionType(AccessRightsModuleEnum module,
      Long level);

  List<DefaultPermissionType> getDefaultPermissionTypeByStaticSectionForView(
      AccessRightsStaticSectionEnum section);

  List<DefaultPermissionType> getDefaultPermissionTypeByDynamicSectionForView(String moduleName,
      String sectionName);

  List<DefaultPermissionType> getDefaultPermissionTypeByStaticSectionForEdit(
      AccessRightsStaticSectionEnum section);

  Set<Long> getPermittedEntitiesOwnersIdsByStaticSectionForView(Long id,
      AccessRightsStaticSectionEnum section);

  Set<Long> getPermittedEntitiesOwnersIdsByDynamicSectionForView(Long id, String moduleName, String sectionName);

  Set<Long> getPermittedEntitiesOwnersIdsByStaticSectionForEdit(Long id,
      AccessRightsStaticSectionEnum section);

  PrivilegeDto getPrivilegeSet(String moduleName, Long entityId);

  Map<Long, Long> getPrivilegeLevelMap(Set<OwnedEntity> ownedEntities,
      AccessRightsModuleEnum module);

  Map<Long, Long> getPrivilegeLevelMapByStaticSection(Set<OwnedEntity> ownedEntities,
      AccessRightsStaticSectionEnum section);

  Map<Long, Long> getPrivilegeLevelMapBySection(Set<OwnedEntity> ownedEntities, String moduleName, String sectionName);

  Long getModuleRelatedDealPrivilegeLevel(Deal deal, long userId, AccessRightsStaticSectionEnum section);

  Map<Long, Long> getSecondLevelPrivilegeLevelMap(Set<OwnedEntityDealOrFundRelated> entities,
      AccessRightsStaticSectionEnum dealSection, AccessRightsStaticSectionEnum fundSection);

  Map<Long, Long> getSecondLevelPrivilegeLevelMapLoan(List<Loan> entities,
      AccessRightsStaticSectionEnum dealSection, AccessRightsStaticSectionEnum fundSection);

  Boolean canAccessFundSection(Long fundId, String sectionName, Long level);

  Boolean canAccessLoan(Long loanId, Long level);

  Boolean canAccessFundCashFlow(Long cashFlowId, Long level);

  Boolean canAccessFundRaising(Long fundRaisingId, Long level);

  Long getDealHistoryPrivilegeLevel(Long dealId);

  void addCustomSectionAndUpdateCustomSectionOrder(CustomSection customSection);

  @Transactional
  void updateAccessRightsSectionAndUpdateCustomSectionOrder(CustomSection newCustomSection, String oldSectionName);

  @Transactional
  void updateCustomSectionOrder(CustomSection newCustomSection);

  void removeCustomSection(CustomSection customSection);
}
