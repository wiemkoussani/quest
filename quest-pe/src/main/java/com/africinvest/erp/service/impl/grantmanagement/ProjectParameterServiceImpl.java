package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.erp.converters.mappers.OtherGovernorateMapper;
import com.africinvest.erp.domain.parameter.OtherGovernorate;
import com.africinvest.erp.dto.grantmanagement.ProjectParameterDto;
import com.africinvest.erp.dto.parameter.OtherGovernorateDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.OtherGovernorateRepository;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.grantmanagement.IProjectParameterService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class ProjectParameterServiceImpl implements IProjectParameterService {

  private final OtherGovernorateRepository otherGovernorateRepository;
  private final OtherGovernorateMapper otherGovernorateMapper;
  private final IParameterTypesService parameterTypesService;

  @Override
  @Transactional
  public ProjectParameterDto getProjectParameters() {
    ProjectParameterDto projectParameterDto = new ProjectParameterDto();
    List<OtherGovernorate> otherGovernorateList = otherGovernorateRepository.findAll();
    List<OtherGovernorateDto> convertedOtherGovernorates = otherGovernorateMapper.otherGovernorateListToOtherGovernorateDtoList(otherGovernorateList);
    projectParameterDto.setGovernorates(convertedOtherGovernorates);
    projectParameterDto.setSectors(parameterTypesService.getCollectionByType(ParameterTypeEnum.PROJECT_SECTOR));
    projectParameterDto.setActivities(parameterTypesService.getCollectionByType(ParameterTypeEnum.PROJECT_ACTIVITY));
    projectParameterDto.setNatureOfInvestments(parameterTypesService.getCollectionByType(ParameterTypeEnum.PROJECT_NATURE_OF_INVESTMENT));
    return projectParameterDto;
  }
}
