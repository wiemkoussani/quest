package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.domain.esg.ActionPlanCategoryParameter;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.domain.relations.BidirectionalRelation;
import com.africinvest.erp.dto.configuration.EntityConfigurationDto;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.crm.ParameterModelDTO;
import com.africinvest.erp.agentic.model.contact.ParameterNameValueModelDTO;
import com.africinvest.erp.dto.esg.ActionPlanCategoryParameterDto;
import com.africinvest.erp.dto.parameter.*;
import com.africinvest.erp.dto.relations.BidirectionalRelationDto;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.views.InvestmentTypeParameterView;
import com.africinvest.erp.views.OrderedParameterView;
import com.africinvest.erp.views.ParameterView;
import java.util.List;
import org.mapstruct.*;

@Mapper(
    config = GlobalMapperConfig.class,
    uses = {
        AIUserMapper.class,
        AfricinvestEntityMapper.class
    },
    implementationName = "QuestParameterMapperImpl")
public interface ParameterMapper {


  //TODO remove and refactor
  @Named("")
  static ParameterDto toParameterDto(Parameter parameter) {
    ParameterDto dto = new ParameterDto();
    if (parameter.getId() != null) {
      dto.setId(parameter.getId());
    }
    if (parameter.getType() != null) {
      dto.setType(parameter.getType());
    }
    if (parameter.getValue() != null) {
      dto.setValue(parameter.getValue());
    }
    dto.setActive(parameter.isActive());
    if (parameter.getSortRank() != null) {
      dto.setSortRank(parameter.getSortRank());
    }
    return dto;
  }

  @Mapping(target = "active", ignore = true)
  ParameterDto parameterToParameterDto(Parameter parameter);

  OrderedParameterDto orderedParameterToOrderedParameterDto(OrderedParameter orderedParameter);

  @Mapping(target = "sortRank", ignore = true)
  SynonymParameterDto synonymParameterToSynonymParameterDto(SynonymParameter synonymParameter);

  @Named(value = "orderedParameterToParameterDto")
  @Mapping(target = "sortRank", ignore = true)
  ParameterDto orderedParameterToParameterDto(OrderedParameter orderedParameter);

  @Named(value = "parameterToOrderedParameterDto")
  @Mapping(target = "sortRank", ignore = true)
  @BeanMapping(qualifiedByName = "completeParameterToOrderedParameterDto")
  OrderedParameterDto parameterToOrderedParameterDto(Parameter parameter);

  Parameter parameterModelDTOToParameter(ParameterModelDTO parameterModelDTO);
  ParameterModelDTO parameterToParameterModelDTO(Parameter parameter);

  @Mapping(target = "value", source = "subType")
  Parameter parameterNameValueDTOToParameter(ParameterNameValueModelDTO parameterNameValueModelDTO);
  @Mapping(target = "subType", source = "value")
  ParameterNameValueModelDTO parameterToParameterNameValueDTO(Parameter parameter);


  @AfterMapping
  @Named("completeParameterToOrderedParameterDto")
  default void completeParameterToOrderedParameterDto(
      @MappingTarget OrderedParameterDto orderedParameterDto, Parameter parameter) {
    if (parameter instanceof OrderedParameter orderedParameter) {
      OrderedParameterDto orderedParameterDto1 = this.orderedParameterToOrderedParameterDto(
          orderedParameter);
      orderedParameterDto.setId(orderedParameterDto1.getId());
      orderedParameterDto.setType(orderedParameterDto1.getType());
      orderedParameterDto.setValue(orderedParameterDto1.getValue());
      orderedParameterDto.setActive(orderedParameterDto1.isActive());
    }
  }

  Parameter parameterDtoToParameter(ParameterDto parameterDto);

  DefaultParameterConfiguration defaultParameterConfigurationDtoToDefaultParameterConfiguration(
      DefaultParameterConfigurationDto defaultParameterConfigurationDto);

  DefaultParameterConfigurationDto defaultParameterConfigurationToDefaultParameterConfigurationDto(
      DefaultParameterConfiguration defaultParameterConfiguration);

  OrderedParameter orderedParameterDtoToOrderedParameter(OrderedParameterDto orderedParameterDto);

  SynonymParameter synonymParameterDtoToSynonymParameter(SynonymParameterDto synonymParameterDto);

  List<ParameterDto> parameterListToParameterDtoList(List<Parameter> parameterList);

  List<Parameter> parameterDtoListToParametersList(List<ParameterDto> parameterDtoList);
  List<SubsidiaryParmeter> SubsidiaryParmeterDtoListToSubsidiaryParmeterList(List<SubsidiaryParmeterDto> subsidiaryParmeterDtoList);

  OtherParameterDto otherParameterToOtherParameterDto(OtherParameter otherParameter);

  OtherParameter otherParameterDtoToOtherParameter(OtherParameterDto otherParameterDto);

  EntityConfiguration entityConfigurationDtoToEntityConfiguration(
      EntityConfigurationDto entityConfigurationDto);

  EntityConfigurationDto entityConfigurationToEntityConfigurationDto(
      EntityConfiguration entityConfiguration);

  FundStatusParameter fundStatusParameterDtoToFundStatusParameter(
      FundStatusParameterDto fundStatusParameterDto);

  FundStatusParameterDto fundStatusParameterToFundStatusParameterDto(
      FundStatusParameter fundStatusParameter);

  @Mapping(target = "type", expression = "java(setActionPlanCategory())")
  ActionPlanCategoryParameterDto actionPlanCategoryParameterToActionPlanCategoryParameterDto(
      ActionPlanCategoryParameter actionPlanCategoryParameter);

  @Mapping(target = "type", expression = "java(setActionPlanCategory())")
  ActionPlanCategoryParameter actionPlanCategoryParameterDtoToActionPlanCategoryParameter(
      ActionPlanCategoryParameterDto actionPlanCategoryParameterDto);

  default ParameterTypeEnum setActionPlanCategory() {
    return ParameterTypeEnum.ACTION_PLAN_CATEGORY;
  }

  @Mapping(target = "type", expression = "java(setSuperInvestmentType())")
  InvestmentTypeDto investmentTypeParameterToInvestmentTypeDto(
      InvestmentTypeParameter investmentTypeParameter);

  @Mapping(target = "type", expression = "java(setSuperInvestmentType())")
  InvestmentTypeParameter investmentTypeDtoToInvestmentTypeParameter(
      InvestmentTypeDto investmentTypeDto);

  default ParameterTypeEnum setSuperInvestmentType() {
    return ParameterTypeEnum.SUPER_INVESTMENT_TYPE;
  }

  @Mapping(target = "type", expression = "java(setBidirectionalRelationType())")
  BidirectionalRelationParameterDto bidirectionalRelationParameterToBidirectionalRelationParameterDto(
      BidirectionalRelationParameter investmentTypeParameter);

  @Mapping(target = "type", expression = "java(setBidirectionalRelationType())")
  BidirectionalRelationParameter bidirectionalRelationParameterDtoToBidirectionalRelationParameter(
      BidirectionalRelationParameterDto investmentTypeDto);


  default ParameterTypeEnum setBidirectionalRelationType() {
    return ParameterTypeEnum.BIDIRECTIONAL_RELATION;
  }

  @Mapping(target = "id", source = "id")
  @Mapping(target = "relationType", source = "relationType")
  @Mapping(target = "relationOwner", source = "relationOwner")
  @Mapping(target = "ownerIsOriginalLink", source = "originalLink")
  @Mapping(target = "ownerDescription", source = "description")
  @Mapping(target = "ownerLink", expression = "java(relation.getOwnerLink())")
  @Mapping(target = "reversedRelationId", source = "opposite.id")
  @Mapping(target = "relatedEntity", source = "opposite.relationOwner")
  @Mapping(target = "relatedEntityIsOriginalLink", source = "opposite.originalLink")
  @Mapping(target = "relatedEntityDescription", source = "opposite.description")
  @Mapping(target = "relatedEntityLink", expression = "java(getRelatedEntityLink(relation))")
  BidirectionalRelationDto bidirectionalRelationToBidirectionalRelationDto(
      BidirectionalRelation relation);

  default String getRelatedEntityLink(BidirectionalRelation relation) {
    if (relation != null && relation.getOpposite() != null) {
      return relation.getOpposite().getOwnerLink();
    }
    return null;
  }

  @Mapping(target = "id", source = "id")
  @Mapping(target = "relationType", source = "relationType")
  @Mapping(target = "relationOwner", source = "relationOwner")
  @Mapping(target = "originalLink", source = "ownerIsOriginalLink")
  @Mapping(target = "description", source = "ownerDescription")
  @Mapping(target = "opposite", ignore = true)
  BidirectionalRelation bidirectionalRelationDtoToBidirectionalRelation(
      BidirectionalRelationDto dto);

  @Mapping(target = "linkId", source = "id")
  @Mapping(target = "entity", source = "opposite.relationOwner")
  @Mapping(target = "description", source = "opposite.description")
  @Mapping(target = "linkType", expression = "java(getRelatedEntityLink(entity))")
  DynamicLinkDto bidirectionalRelationToDynamicLinkDto(BidirectionalRelation entity);

  @Mapping(target = "linkId", source = "id")
  @Mapping(target = "entity", source = "opposite.relationOwner")
  @Mapping(target = "description", source = "description")
  @Mapping(target = "linkType", expression = "java(getRelatedEntityLink(entity))")
  DynamicLinkDto bidirectionalRelationToAuditDynamicLinkDto(BidirectionalRelation entity);

  OrderedParameter orderedParameterViewToOrderedParameter(OrderedParameterView orderedParameterView);

  Parameter parameterViewToParameterView(ParameterView parameter);

  InvestmentTypeParameter investmentTypeParameterViewToInvestmentTypeParameter(InvestmentTypeParameterView investmentTypeParameter);

    default ParameterTypeEnum setSubsidiaryParmeterType() {
        return ParameterTypeEnum.USER_SUBSIDIARY;
    }

    @Mapping(target = "type", expression = "java(setSubsidiaryParmeterType())")
    SubsidiaryParmeterDto subsidiaryParmeterToSubsidiaryParmeterDto(
            SubsidiaryParmeter subsidiaryParmeter);

    @Mapping(target = "type", expression = "java(setSubsidiaryParmeterType())")
    SubsidiaryParmeter SubsidiaryParmeterDtoToSubsidiaryParmeter(
            SubsidiaryParmeterDto subsidiaryParmeterDto);

}
