package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.compliance.ComplianceRuleEventModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.CustomFieldMapper;
import com.africinvest.erp.domain.complianceRule.*;
import com.africinvest.erp.dto.complianceRule.*;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityFieldRepository;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityRepository;
import com.africinvest.erp.repository.complianceRule.ComplianceOperatorRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class, CustomFieldMapper.class})

public abstract class ComplianceRuleMapper {

  @Autowired
  protected ComplianceEntityRepository complianceEntityRepository;
  @Autowired
  protected ComplianceOperatorRepository complianceOperatorRepository;
  @Autowired
  protected ComplianceEntityFieldRepository complianceEntityFieldRepository;
  @Autowired
  protected CustomFieldMapper customFieldMapper;


  public abstract ComplianceEntityDto complianceEntityToComplianceEntityDto(
      ComplianceEntity complianceEntity);

  public abstract ComplianceEntityFieldFilterDto ComplianceEntityFieldFilterToComplianceEntityFieldFilterDto(
      ComplianceEntityFieldFilter filter);

  public ComplianceEntityFieldDto complianceEntityFieldToComplianceEntityFieldDto(
      ComplianceEntityField field) {
    if (field instanceof ComplianceEntityCustomField customField) {
      return complianceEntityCustomFieldToComplianceEntityCustomFieldDto(
          customField);
    }
    return setComplianceEntityFieldDto(field, new ComplianceEntityFieldDto());
  }

  @Mapping(target = "createdBy", expression = "java(complianceRule.getUser() != null ? complianceRule.getUser().getFullName() : null)")
  @Mapping(target = "scope", source = "scope.name")
  @Mapping(target = "relatedFields", source = "operandsSet", qualifiedByName = "mapRelatedFields")
  public abstract ComplianceRuleEventModelDTO complianceRuleToComplianceRuleEventModelDTO (ComplianceRule complianceRule);

  @Named("mapRelatedFields")
  protected Set<String> mapRelatedFields(Set<ComplianceRuleOperand> operands) {
    if (operands == null) return new HashSet<>();
    return operands.stream()
            .filter(o -> o.getField() != null)
            .map(o -> o.getField().getFieldName())
            .collect(Collectors.toSet());
  }


  @Mapping(target = "possibleValues", source = "field", qualifiedByName = "getPossibleValues")
  @Mapping(target = "namedEntity", source = "field", qualifiedByName = "getNamedEntity")
  protected abstract ComplianceEntityFieldDto setComplianceEntityFieldDto(
      ComplianceEntityField field,
      @MappingTarget ComplianceEntityFieldDto complianceEntityFieldDto);


  @Deprecated
  public ComplianceEntityCustomFieldDto complianceEntityCustomFieldToComplianceEntityCustomFieldDto(
      ComplianceEntityCustomField field) {
    ComplianceEntityCustomFieldDto fieldDto = new ComplianceEntityCustomFieldDto();
    fieldDto = (ComplianceEntityCustomFieldDto) setComplianceEntityFieldDto(field, fieldDto);
    fieldDto.setCustomField(customFieldMapper.customFieldToCustomFieldShortcutDto(field.getCustomField()));
    return fieldDto;

  }


  @Mapping(target = "typeIsOperator", source = "methodName", qualifiedByName = "getTypeIsOperator")
  @Mapping(target = "followsRuleOperator", source = "methodName", qualifiedByName = "getFollowsRuleOperator")
  public abstract ComplianceOperatorDto complianceOperatorToComplianceOperatorDto(
      ComplianceOperator operator);


  @Mapping(target = "scope", source = "scope.id", qualifiedByName = "getComplianceEntityById")
  @Mapping(target = "operandsSet", source = "operandsList")
  public abstract ComplianceRule complianceRuleDtoToComplianceRule(
      ComplianceRuleDto complianceRuleDto);


  @Mapping(target = "field", source = "field.id", qualifiedByName = "getComplianceEntityFieldById")
  @Mapping(target = "operator", source = "operator.id", qualifiedByName = "getComplianceOperatorById")
  @Mapping(target = "values", source = "complianceRuleOperandDto", qualifiedByName = "valueConverterFromDto")
  public abstract ComplianceRuleOperand complianceRuleOperandDtoToComplianceRuleOperand(
      ComplianceRuleOperandDto complianceRuleOperandDto);


  @Mapping(target = "values", source = "operand", qualifiedByName = "valueConverterToDto")
  public abstract ComplianceRuleOperandDto complianceRuleOperandToComplianceRuleOperandDto(
      ComplianceRuleOperand operand);


  @Mapping(target = "operandsList", source = "operandsSet")
  public abstract ComplianceRuleDto complianceRuleToComplianceRuleDto(ComplianceRule rule);

  @Named("valueConverterFromDto")
  protected List<Object> valueConverterFromDto(ComplianceRuleOperandDto operand) {
    if (operand.getField().getFieldType().equals(Date.class.getCanonicalName())) {
      return operand.getValues().stream().map(value ->
      {
        if(value.equals("TODAY"))
          return value;
        else
          return  (Object) new Date((Long) value);
      }

      ).toList();
    } else {
      return operand.getValues();
    }
  }

  @Named("valueConverterToDto")
  protected List<Object> valueConverterToDto(ComplianceRuleOperand operand) {
    if (operand.getField().getFieldType().equals(Date.class.getCanonicalName())) {
      return operand.getValues().stream().map(value ->
      {
        if(value.equals("TODAY"))
          return value;
        else
          return   (Object) ((Date) value).getTime();
      }

      ).toList();
    } else {
      return operand.getValues();
    }
  }

  @Named("getPossibleValues")
  protected List<String> getPossibleValues(ComplianceEntityField complianceEntityField) {
    return complianceEntityField.getFieldOfEntityType() ?
        complianceEntityField.getTypeIsMapping().keySet().stream().toList()
        : complianceEntityField.getEnumValuesMapping().keySet().stream().toList();
  }

  @Named("getNamedEntity")
  protected boolean getNamedEntity(ComplianceEntityField complianceEntityField) {
    return complianceEntityField.getNamedEntityWithAfricinvest()
        || complianceEntityField.getNamedEntityWithString();
  }

  @Named("getTypeIsOperator")
  protected boolean getTypeIsOperator(String operatorName) {
    return operatorName.equals("typeIs");
  }

  @Named("getFollowsRuleOperator")
  protected boolean getFollowsRuleOperator(String operatorName) {
    return operatorName.equals("followsRule");
  }

  @Named("getComplianceEntityById")
  protected ComplianceEntity getComplianceEntityById(Long id) {
    return complianceEntityRepository.getReferenceById(id);
  }

  @Named("getComplianceEntityFieldById")
  protected ComplianceEntityField getComplianceEntityFieldById(Long id) {
    return complianceEntityFieldRepository.getReferenceById(id);
  }

  @Named("getComplianceOperatorById")
  protected ComplianceOperator getComplianceOperatorById(Long id) {
    return complianceOperatorRepository.getReferenceById(id);
  }


}
