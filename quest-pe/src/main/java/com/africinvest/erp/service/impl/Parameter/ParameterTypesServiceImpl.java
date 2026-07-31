package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.crm.ParameterModelDTO;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ParameterTypesServiceImpl implements IParameterTypesService {

  private final ParameterRepository parameterRepository;

  private final ParameterMapper parameterMapper;


  @Override
  public List<ParameterDto> getCollectionByType(ParameterTypeEnum paramType) {
    List<Parameter> paramList = parameterRepository.findByTypeAndActiveTrueOrderBySortRankAsc(
        paramType);
    return paramList.stream().map(parameterMapper::parameterToParameterDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<Parameter> getParameterByType(ParameterTypeEnum paramType) {
    return parameterRepository.findByTypeAndActiveTrueOrderBySortRankAsc(
            paramType);

  }

  @Override
  public List<ParameterDto> getParameterByType(List<String> paramType) {
//    ParameterTypeEnum parameterTypeEnum=null;
//    if(paramType.equals("COMMITTEE_MEMBER")) parameterTypeEnum=ParameterTypeEnum.COMMITTEE_MEMBER;
//    else if (paramType.equals("DEAL_STAKEHOLDER_ROLE")) parameterTypeEnum=ParameterTypeEnum.DEAL_STAKEHOLDER_ROLE;
    List<ParameterTypeEnum> parameterTypeEnumList = Arrays.asList(ParameterTypeEnum.COMMITTEE_MEMBER,ParameterTypeEnum.DEAL_STAKEHOLDER_ROLE);
    List<Parameter> paramList= new ArrayList<>();
//    if(parameterTypeEnum!=null){
      paramList = parameterRepository.findByTypeInAndActiveTrueOrderBySortRankAsc(
              parameterTypeEnumList);
//    }
    return paramList.stream().map(parameterMapper::parameterToParameterDto)
            .collect(Collectors.toList());
  }

  @Override
  public List<ParameterModelDTO> getParameterValueByType(ParameterTypeEnum paramType) {
    return getParameterByType(paramType)
            .stream()
            .map(parameterMapper::parameterToParameterModelDTO)
            .collect(Collectors.toList());

  }

}
