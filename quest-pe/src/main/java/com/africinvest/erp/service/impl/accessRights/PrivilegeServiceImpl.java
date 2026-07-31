package com.africinvest.erp.service.impl.accessRights;


import com.africinvest.erp.converters.mappers.AccessRightsMapper;
import com.africinvest.erp.domain.accessRights.AccessRightsSection;
import com.africinvest.erp.domain.accessRights.Module;
import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.dto.accessRights.PrivilegeDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.repository.accessRights.AccessRightsSectionRepository;
import com.africinvest.erp.repository.accessRights.ModuleRepository;
import com.africinvest.erp.repository.accessRights.PrivilegeRepository;
import com.africinvest.erp.service.accessRights.IPrivilegeService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;


@AllArgsConstructor
@Service
public class PrivilegeServiceImpl implements IPrivilegeService {

  private final PrivilegeRepository privilegeRepository;
  private final ModuleRepository moduleRepository;
  private final AccessRightsMapper accessRightsMapper;
  private final AccessRightsSectionRepository accessRightsSectionRepository;

  public Privilege savePrivilege(PrivilegeDto privilegeDto) {
    Privilege privilege = accessRightsMapper.privilegeDtoToPrivilege(privilegeDto);
    if (privilege.getLevel() < PrivilegeLevelsConstants.VIEW_ACCESS) {
      privilege.setViewSections(new HashSet<>());
      privilege.setEditSections(new HashSet<>());
    } else {
      List<AccessRightsSection> sections = accessRightsSectionRepository.findAll();
      Set<AccessRightsSection> viewSet = sections.stream().filter(section -> privilegeDto.getViewSet().contains(section.getSectionName()))
          .collect(Collectors.toSet());
      Set<AccessRightsSection> editSet = sections.stream().filter(section -> privilegeDto.getEditSet().contains(section.getSectionName()))
          .collect(Collectors.toSet());
      privilege.setViewSections(viewSet);
      privilege.setEditSections(editSet);
    }
    privilege = privilegeRepository.save(privilege);
    return privilege;
  }

  public void addPrivilege(Privilege privilege, Privilege newPrivilege) {
    privilege.setLevel(Math.max(privilege.getLevel(), newPrivilege.getLevel()));
    privilege.getEditSections().addAll(newPrivilege.getEditSections());
    privilege.getViewSections().addAll(newPrivilege.getViewSections());
  }

  @Override
  public Privilege getPrivilege(AccessRightsModuleEnum moduleName, List<Long> ownerIds, Long userId, Set<Long> fundTeamIds,
      Set<Long> dealTeamIds) {
    Module module = moduleRepository.findModuleByName(moduleName);
    Privilege privilege = new Privilege();
    privilege.setLevel(PrivilegeLevelsConstants.NO_ACCESS);
    if (ownerIds.contains(userId)) {
      addPrivilege(privilege, module.getOwnerPrivilege());
    }
    if (module.getName().equals(AccessRightsModuleEnum.COMMITTEE)) {
      if (!Collections.disjoint(Collections.singleton(userId), fundTeamIds)) {
        addPrivilege(privilege, module.getFundTeamPrivilege());
      }

      if (!Collections.disjoint(Collections.singleton(userId), dealTeamIds)) {
        addPrivilege(privilege, module.getDealTeamPrivilege());
      }
    } else {
      if (!Collections.disjoint(ownerIds, fundTeamIds)) {
        addPrivilege(privilege, module.getFundTeamPrivilege());
      }

      if (!Collections.disjoint(ownerIds, dealTeamIds)) {
        addPrivilege(privilege, module.getDealTeamPrivilege());
      }
    }

    addPrivilege(privilege, module.getPublicPrivilege());
    return privilege;
  }

  @Override
  public Privilege getPrivilege(String moduleName, String sectionName, List<Long> ownerIds, Long userId, Set<Long> fundTeamIds,
      Set<Long> dealTeamIds) {
    Module module = moduleRepository.findByName(moduleName);
    Privilege privilege = new Privilege();
    privilege.setLevel(PrivilegeLevelsConstants.NO_ACCESS);
    if (ownerIds.contains(userId)) {
      addPrivilege(privilege, module.getOwnerPrivilege());
    }
    if (module.getName().equals(AccessRightsModuleEnum.COMMITTEE)) {
      if (!Collections.disjoint(Collections.singleton(userId), fundTeamIds)) {
        addPrivilege(privilege, module.getFundTeamPrivilege());
      }

      if (!Collections.disjoint(Collections.singleton(userId), dealTeamIds)) {
        addPrivilege(privilege, module.getDealTeamPrivilege());
      }
    } else {
      if (!Collections.disjoint(ownerIds, fundTeamIds)) {
        addPrivilege(privilege, module.getFundTeamPrivilege());
      }

      if (!Collections.disjoint(ownerIds, dealTeamIds)) {
        addPrivilege(privilege, module.getDealTeamPrivilege());
      }
    }
    addPrivilege(privilege, module.getPublicPrivilege());
    return privilege;
  }

  @Override
  public Privilege getDealFundPrivilege(AccessRightsModuleEnum moduleName, List<Long> ownerIds, Long userId, Set<Long> fundTeamIds,
      Set<Long> dealTeamIds) {
    Module module = moduleRepository.findModuleByName(moduleName);
    Privilege privilege = new Privilege();
    privilege.setLevel(PrivilegeLevelsConstants.NO_ACCESS);
    if (ownerIds.contains(userId)) {
      addPrivilege(privilege, module.getOwnerPrivilege());
    }
    if (fundTeamIds.contains(userId)) {
      addPrivilege(privilege, module.getFundTeamPrivilege());
    }

    if (dealTeamIds.contains(userId)) {
      addPrivilege(privilege, module.getDealTeamPrivilege());
    }
    addPrivilege(privilege, module.getPublicPrivilege());
    return privilege;
  }

  @Override
  public Long getPrivilegeLevelBySection(AccessRightsStaticSectionEnum section, List<Long> ownerIds, Long userId, Set<Long> teamIds) {
    Privilege userPrivilege = getUserPrivilege(section.getAccessRightsModuleEnum(), ownerIds, teamIds, userId);
    return calculatePrivilegeLevel(userPrivilege, section);
  }


  @Override
  public Privilege getUserPrivilege(AccessRightsModuleEnum moduleName, List<Long> ownerIds, Set<Long> teamIds, Long userId) {
    Module module = moduleRepository.findModuleByName(moduleName);
    if (ownerIds.contains(userId)) {
      return module.getOwnerPrivilege();
    } else if (teamIds.contains(userId)) {
      return module.getFundTeamPrivilege();
    } else {
      return module.getPublicPrivilege();
    }
  }

  public Long calculatePrivilegeLevel(Privilege privilege, AccessRightsStaticSectionEnum section) {
    Set<String> viewSet = privilege.getViewSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet());
    Set<String> editSet = privilege.getEditSections().stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet());

    if (viewSet.contains(section.toString())) {
      if (editSet.contains(section.toString())) {
        return PrivilegeLevelsConstants.FULL_ACCESS;
      } else {
        return PrivilegeLevelsConstants.VIEW_ACCESS;
      }
    } else {
      return PrivilegeLevelsConstants.LIST_ACCESS;
    }
  }
}