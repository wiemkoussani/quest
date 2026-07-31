package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.dto.deal.StakeholderDto;
import com.africinvest.erp.agentic.model.deal.StakeholderModelDTO;
import org.mapstruct.*;

import java.util.List;
@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class, AfricinvestEntityMapper.class, SubmittedFormMapper.class})

public interface DealStakeholderMapper {


  Stakeholder stakeholderDtoToDealStakeholder(StakeholderDto dto);

  @Named("copyStakeholder")
  @Mapping(target = "id", ignore = true)
  Stakeholder copyStakeholder(Stakeholder stakeholder);


  StakeholderDto stakeholderToDealStakeholderDto(Stakeholder stakeholder);


  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "role", source = "role")
  void stakeholderDtoToDealStakeholder(@MappingTarget Stakeholder stakeholder, StakeholderDto dto);;

    @Mapping(target = "name", source = "stakeholderInfo", qualifiedByName = "getStakeholderName")
    @Mapping(target = "role", source = "role.value")
    StakeholderModelDTO stakeholderToStakeholderModelDto(Stakeholder stakeholder);

    List<StakeholderModelDTO> stakeholderListToStakeholderModelDtoList(List<Stakeholder> stakeholders);

    @Named("getStakeholderName")
    default String getStakeholderName(AfricinvestEntitySummary stakeholderInfo) {
        if (stakeholderInfo == null) return null;
        return stakeholderInfo.getName();
    }

}
