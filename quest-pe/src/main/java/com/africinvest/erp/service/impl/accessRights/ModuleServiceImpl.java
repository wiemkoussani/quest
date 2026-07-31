package com.africinvest.erp.service.impl.accessRights;

import com.africinvest.erp.converters.mappers.AccessRightsMapper;
import com.africinvest.erp.domain.accessRights.AccessRightsSection;
import com.africinvest.erp.domain.accessRights.Module;
import com.africinvest.erp.dto.accessRights.ModuleDto;
import com.africinvest.erp.dto.accessRights.PrivilegeDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.repository.accessRights.AccessRightsSectionRepository;
import com.africinvest.erp.repository.accessRights.ModuleRepository;
import com.africinvest.erp.service.accessRights.IModuleService;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ModuleServiceImpl implements IModuleService {

  private final ModuleRepository moduleRepository;
  private final PrivilegeServiceImpl privilegeService;
  private final AccessRightsMapper accessRightsMapper;
  private final AccessRightsSectionRepository accessRightsSectionRepository;

  @Override
  public List<ModuleDto> getAllModules() {
    List<Module> modules = moduleRepository.findAll();
    List<AccessRightsSection> sections = accessRightsSectionRepository.findAll();
    List<ModuleDto> moduleDtos = accessRightsMapper.moduleListToModuleDTOList(modules);

    moduleDtos.forEach(moduleDto -> {
      Set<String> setSubModuleSet = sections.stream()
          .filter(subModule -> subModule.getModule().equals(moduleDto.getName()))
          .sorted(Comparator
              .comparingInt(AccessRightsSection::getRankOrder)
          )
          .map(AccessRightsSection::getSectionName)
          .collect(Collectors.toCollection(LinkedHashSet::new));

      moduleDto.setSubModuleSet(setSubModuleSet);
    });

    return moduleDtos;
  }

  @Override
  public ModuleDto saveModule(ModuleDto moduleDTO) {
    Module module;
    if (moduleDTO.getId() != null) {
      module = moduleRepository.findById(moduleDTO.getId()).orElseThrow(
          () -> new EntityNotFoundException("Module with id " + moduleDTO.getId() + " not found"));
    } else {
      module = accessRightsMapper.moduleDTOToModule(moduleDTO);
    }
    return updateModule(moduleDTO, module);
  }


  public ModuleDto updateModule(ModuleDto moduleDTO, Module module) {
    PrivilegeDto ownerPrivilegeDto = moduleDTO.getOwnerPrivilege();
    if (ownerPrivilegeDto != null) {
      module.setOwnerPrivilege(
          privilegeService.savePrivilege(ownerPrivilegeDto));
    }

    PrivilegeDto fundTeamPrivilege = moduleDTO.getFundTeamPrivilege();
    if (fundTeamPrivilege != null) {
      module.setFundTeamPrivilege(
          privilegeService.savePrivilege(fundTeamPrivilege));
    }

    PrivilegeDto dealTeamPrivilege = moduleDTO.getDealTeamPrivilege();
    if (dealTeamPrivilege != null && module.getName() != AccessRightsModuleEnum.COMMITTEE
        && module.getName() != AccessRightsModuleEnum.FUND) {
      module.setDealTeamPrivilege(
          privilegeService.savePrivilege(dealTeamPrivilege));
    }

    PrivilegeDto publicPrivilegeDto = moduleDTO.getPublicPrivilege();
    if (publicPrivilegeDto != null) {
      module.setPublicPrivilege(
          privilegeService.savePrivilege(publicPrivilegeDto));
    }
    module.setAuditField(!module.getAuditField());
    module = moduleRepository.save(module);
    ModuleDto dto = accessRightsMapper.moduleToModuleDTO(module);

    Set<String> sections = accessRightsSectionRepository.findByModule(module.getName()).stream()
        .map(AccessRightsSection::getSectionName).collect(Collectors.toSet());
    dto.setSubModuleSet(sections);
    return dto;
  }

  public Set<AccessRightsStaticSectionEnum> getSubModulesByModuleName(String moduleName) {
    return Arrays.stream(AccessRightsStaticSectionEnum.values())
        .filter(section -> section.toString()
            .startsWith(moduleName)).collect(
            Collectors.toSet());
  }

}