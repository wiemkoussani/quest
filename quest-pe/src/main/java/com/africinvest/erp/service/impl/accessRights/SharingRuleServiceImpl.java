package com.africinvest.erp.service.impl.accessRights;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.SharingRuleMapper;
import com.africinvest.erp.domain.accessRights.AccessRightsSection;
import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.domain.accessRights.SharingRule;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.accessRights.SharingRuleDto;
import com.africinvest.erp.dto.accessRights.SharingRuleSummaryDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.repository.accessRights.AccessRightsSectionRepository;
import com.africinvest.erp.repository.accessRights.PrivilegeRepository;
import com.africinvest.erp.repository.accessRights.SharingRuleRepository;
import com.africinvest.erp.repository.specification.SharingRuleSpecification;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.accessRights.ISharingRuleService;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class SharingRuleServiceImpl implements ISharingRuleService {


  private final PrivilegeRepository privilegeRepository;
  private SharingRuleRepository sharingRuleRepository;
  private SharingRuleMapper sharingRuleMapper;
  private IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private AccessRightsSectionRepository accessRightsSectionRepository;

  private static final Long MAX_LEVEL = 4L;
  private static final Long DEFAULT_LEVEL = 0L;


  @Override
  @Transactional
  public ResultListWrapper<SharingRuleSummaryDto> getSharingRuleSummaryDtoPage(int pageNumber, int itemPerPage, String moduleName,
      String searchTerm) {
    AccessRightsModuleEnum accessRightsModuleEnum = findAccessRightModuleEnumByName(moduleName);
    if (accessRightsModuleEnum == null) {
      return new ResultListWrapper<>(0L, new ArrayList<>());
    }
    Specification<SharingRule> specification = createSharingRuleSpecification(accessRightsModuleEnum, searchTerm);
    Page<SharingRule> sharingRules = sharingRuleRepository.findAll(specification, PageRequest.of(pageNumber - 1, itemPerPage));

    return convertToResultListWrapper(sharingRules);
  }

  private Specification<SharingRule> createSharingRuleSpecification(AccessRightsModuleEnum accessRightsModuleEnum, String searchTerm) {
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC", "", searchTerm);
    specificationConfig.setSearchFields(Arrays.asList("name", "description"));
    return Specification.where(new EntitySpecification<>(new SharingRuleSpecification(accessRightsModuleEnum), specificationConfig));
  }

  private ResultListWrapper<SharingRuleSummaryDto> convertToResultListWrapper(Page<SharingRule> sharingRules) {
    long count = sharingRules.getTotalElements();
    List<SharingRuleSummaryDto> result = sharingRules.stream().map(sharingRuleMapper::sharingRuleToSharingRuleSummaryDto)
        .collect(Collectors.toList());
    return new ResultListWrapper<>(count, result);
  }


  @Override
  @Transactional
  public void deleteSharingRule(long id) {
    sharingRuleRepository.deleteById(id);
  }

  @Override
  @Transactional
  public SharingRuleDto saveSharingRule(SharingRuleDto sharingRuleDto) {
    SharingRule sharingRule = sharingRuleMapper.sharingRuleDtoToSharingRule(sharingRuleDto);
    List<AccessRightsSection> sections = accessRightsSectionRepository.findAll();
    Set<AccessRightsSection> viewSet = sections.stream()
        .filter(section -> sharingRuleDto.getPrivilege().getViewSet().contains(section.getSectionName())).collect(Collectors.toSet());
    Set<AccessRightsSection> editSet = sections.stream()
        .filter(section -> sharingRuleDto.getPrivilege().getEditSet().contains(section.getSectionName())).collect(Collectors.toSet());
    sharingRule.getPrivilege().setViewSections(viewSet);
    sharingRule.getPrivilege().setEditSections(editSet);

    if (sharingRuleDto.getId() != null) {
      SharingRule savedsharingRule = sharingRuleRepository.findById(sharingRuleDto.getId()).orElse(null);
      if (savedsharingRule != null) {
        sharingRule.setAuditField(savedsharingRule.getAuditField());
      } else {
        sharingRule.setAuditField(false);
      }
    }
    accessRightsSharingRuleService.updateAccessRights(sharingRule);
    Privilege privilege = privilegeRepository.save(sharingRule.getPrivilege());
    sharingRule.setAuditField(!sharingRule.getAuditField());
    sharingRule.setPrivilege(privilege);
    sharingRule = sharingRuleRepository.save(sharingRule);
    return sharingRuleMapper.sharingRuleToSharingRuleDto(sharingRule);
  }

  public Map<Long, Set<Long>> getEntityIdsUserCanAccessPerLevel(Long userId, AccessRightsModuleEnum scope) {

    Map<Long, Set<Long>> levelMap = new HashMap<>();
    for (Long level = 1L; level <= MAX_LEVEL; level++) {
      levelMap.put(level, accessRightsSharingRuleService.getEntityIdsUserCanAccess(userId, level, scope));
    }
    return levelMap;
  }

  @Override
  public Map<Long, Set<Long>> getEntityIdsUserCanAccessPerLevelBySection(Long userId, AccessRightsStaticSectionEnum section) {
    Map<Long, Set<Long>> levelMap = accessRightsSharingRuleService.getLevelMapUsingSection(userId, section);
    return levelMap;
  }

  @Override
  public Map<Long, Set<Long>> getEntityIdsUserCanAccessPerLevelBySection(Long userId, String module, String section) {
    Map<Long, Set<Long>> levelMap = accessRightsSharingRuleService.getLevelMapUsingSection(userId, module, section);
    return levelMap;
  }

  public Long getSharingRulePrivilege(Long entityId, Map<Long, Set<Long>> levelMap) {
    for (Long level = MAX_LEVEL; level > DEFAULT_LEVEL; level--) {
      if (levelMap.get(level).contains(entityId)) {
        return level;
      }
    }
    return DEFAULT_LEVEL;
  }

  private AccessRightsModuleEnum findAccessRightModuleEnumByName(String enumName) {
    try {
      return AccessRightsModuleEnum.valueOf(enumName.toUpperCase());
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  @Override
  public SharingRuleDto getSharingRuleDtoById(Long id) {
    SharingRule sharingRule = sharingRuleRepository.findById(id).orElse(null);
    SharingRuleDto sharingRuleDto = sharingRuleMapper.sharingRuleToSharingRuleDto(sharingRule);
    Set<AccessRightsSection> sections = accessRightsSectionRepository.findByModule(sharingRule.getModule().getName());
    Set<String> subModuleSet = sections.stream()
        .sorted(Comparator.comparing(AccessRightsSection::isDynamicSection).thenComparingInt(AccessRightsSection::getRankOrder))
        .map(AccessRightsSection::getSectionName).collect(Collectors.toCollection(LinkedHashSet::new));

    sharingRuleDto.getModule().setSubModuleSet(subModuleSet);
    return sharingRuleDto;
  }
}
