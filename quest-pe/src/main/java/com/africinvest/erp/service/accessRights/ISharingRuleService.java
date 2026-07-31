package com.africinvest.erp.service.accessRights;

import com.africinvest.erp.dto.accessRights.SharingRuleDto;
import com.africinvest.erp.dto.accessRights.SharingRuleSummaryDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import java.util.Map;
import java.util.Set;
import jakarta.transaction.Transactional;

public interface ISharingRuleService {

  @Transactional
  ResultListWrapper<SharingRuleSummaryDto> getSharingRuleSummaryDtoPage(int pageNumber, int itemPerPage, String moduleName,
      String searchTerm);

  @Transactional
  void deleteSharingRule(long id);

  @Transactional
  SharingRuleDto saveSharingRule(SharingRuleDto sharingRuleDto);

  Map<Long, Set<Long>> getEntityIdsUserCanAccessPerLevel(Long userId, AccessRightsModuleEnum scope);

  Map<Long, Set<Long>> getEntityIdsUserCanAccessPerLevelBySection(Long userId, AccessRightsStaticSectionEnum section);

  Map<Long, Set<Long>> getEntityIdsUserCanAccessPerLevelBySection(Long userId, String module, String section);

  Long getSharingRulePrivilege(Long entityId, Map<Long, Set<Long>> levelMap);

  public SharingRuleDto getSharingRuleDtoById(Long id);

}
