package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.accessRights.AccessRightsSection;
import com.africinvest.erp.domain.accessRights.Module;
import com.africinvest.erp.domain.accessRights.Privilege;
import com.africinvest.erp.dto.accessRights.ModuleDto;
import com.africinvest.erp.dto.accessRights.PrivilegeDto;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;

import java.util.*;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {})
public interface AccessRightsMapper {

  @Mapping(target = "subModuleSet", ignore = true)
  ModuleDto moduleToModuleDTO(Module module);

  @Mapping(target = "viewSet", source = "viewSections", qualifiedByName = "geSetNames")
  @Mapping(target = "editSet", source = "editSections", qualifiedByName = "geSetNames")
  PrivilegeDto privilegeToPrivilegeDto(Privilege privilege);

  List<ModuleDto> moduleListToModuleDTOList(List<Module> modules);

  Module moduleDTOToModule(ModuleDto moduleDTO);

  @Mapping(target = "viewSet", ignore = true)
  @Mapping(target = "editSet", ignore = true)
  Privilege privilegeDtoToPrivilege(PrivilegeDto privilegeDTO);

  @Named("geSetNames")
  default Set<String> geSetNames(Set<AccessRightsSection> accessRightsSectionRepositories) {
    return accessRightsSectionRepositories.stream().map(AccessRightsSection::getSectionName).collect(Collectors.toSet());
  }

  private Set<AccessRightsStaticSectionEnum> sortEnumSet(Set<AccessRightsStaticSectionEnum> targetSet) {
    List<AccessRightsStaticSectionEnum> referenceEnumOrder = Arrays.asList(AccessRightsStaticSectionEnum.values());
    referenceEnumOrder.sort(Comparator.comparingInt(AccessRightsStaticSectionEnum::getSortRank));
    List<String> referenceOrder = referenceEnumOrder.stream().map(val -> val.name()).collect(Collectors.toUnmodifiableList());
    List<AccessRightsStaticSectionEnum> targetList = new ArrayList<>(targetSet);
    targetList.sort(Comparator.comparingInt(e -> {
      int index = referenceOrder.indexOf(e.name());
      return index == -1 ? Integer.MAX_VALUE : index;
    }));
    return new LinkedHashSet<>(targetList);
  }
}
