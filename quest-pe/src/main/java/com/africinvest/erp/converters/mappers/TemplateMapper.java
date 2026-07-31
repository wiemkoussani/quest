package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.*;
import com.africinvest.erp.dto.deliverables.*;
import com.africinvest.erp.enumerations.PeriodEnum;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static java.util.stream.Collectors.toSet;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class, ProfileMapper.class})
public interface TemplateMapper {

  TemplateDto templateToTemplateDto(Template template);

  Template templateDtoToTemplate(TemplateDto templateDto);

  List<Template> templateDtoListToTemplateList(List<TemplateDto> templateDtoList);

  Set<Template> templateDtoSetToTemplateSet(Set<TemplateDto> templateDtoSet);

  List<TemplateDto> templateListToTemplateDtoList(List<Template> templateList);

  Set<TemplateDto> templateSetToTemplateDtoSet(Set<Template> templateSet);

  @Mapping(target = "templateInstanceId", source = "templateInstance.id")
  @Mapping(target = "schema", source = "templateInstance.representation")
  @Mapping(target = "templateName", source = "templateInstance.template.name")
  @Mapping(target = "displayMode", source = "templateInstance.template.displayMode")
  TemplateDataDto templateDataToTemplateDataDto(TemplateData templateData);


  @Mapping(target = "name", source = "templateInstance.template.name")
  @Mapping(target = "description", source = "templateInstance.template.description")
  @Mapping(target = "category", source = "templateInstance.template.categoryParam")
  @Mapping(target = "displayMode", source = "templateInstance.template.displayMode")
  TemplateInstanceDto templateInstanceToTemplateInstanceDto(TemplateInstance templateInstance);

  @Named("cloneTemplate")
  @Mapping(target = "id", ignore = true)
  Template cloneTemplate(TemplateDto dto);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "template", ignore = true)
  TemplateInstance cloneTemplateInstance(TemplateInstance instance);

  @Mapping(target = "metricKey", source = "metric.key")
  @Mapping(target = "metricName", source = "metric.label")
  @Mapping(target = "periodicity", source = "periodicity", qualifiedByName = "toPeriodEnum")
  CrossFormula crossFormulaDtoToCrossFormula(CrossFormulaDto crossFormulaDto);

  @Mapping(target = "metric.key", source = "metricKey")
  @Mapping(target = "metric.label", source = "metricName")
  CrossFormulaDto crossFormulaToCrossFormulaDto(CrossFormula crossFormula);

  List<CrossFormulaDto> crossFormulaListToCrossFormulaDtoList(List<CrossFormula> crossFormulaList);

  @Mapping(target = "category", source = "categoryParam.value")
  TemplateGroupDto templateGroupToTemplateGroupDto(TemplateGroup templateGroup);

  TemplateGroup templateGroupDtoToTemplateGroup(TemplateGroupDto templateGroupDto);

  List<TemplateGroupDto> templateGroupListToTemplateGroupDtoList(
      List<TemplateGroup> templateGroupList);

  @Mapping(target = "category", source = "categoryParam")
  @Mapping(target = "order", source = "rank")
  @Mapping(target = "companiesShortName", source = "companies", qualifiedByName = "companySetToCompanyShortNameSet")
  TemplateRuleDto templateRuleToTemplateRuleDto(TemplateRule templateRule);

  @Named("companySetToCompanyShortNameSet")
  default Set<String> companySetToCompanyShortNameSet(Set<Company> companies) {
    if (companies != null) {
      return companies.stream().filter(Objects::nonNull).map(Company::getShortName)
          .collect(toSet());
    } else {
      return new HashSet<>();
    }
  }

  List<TemplateRuleDto> templateRuleListToTemplateRuleDtoList(List<TemplateRule> templateRuleList);

  @Mapping(target = "category", source = "categoryParam.value")
  TemplateDefaultAllocationDto templateDefaultAllocationToTemplateDefaultAllocationDto(
      TemplateDefaultAllocation templateDefaultAllocation);

  default String toPeriodString(PeriodEnum periodicity) {
    if (periodicity != null) {
      return switch (periodicity) {
        case MONTHLY -> "Monthly";
        case QUARTERLY -> "Quarterly";
        case HALF_YEARLY -> "Semi-annually";
        case ANNUAL -> "Annually";
        default -> null;
      };
    } else {
      return null;
    }
  }

  @Named("toPeriodEnum")
  default PeriodEnum toPeriodEnum(String periodicity) {
    if (periodicity != null) {
      return switch (periodicity) {
        case "Monthly" -> PeriodEnum.MONTHLY;
        case "Quarterly" -> PeriodEnum.QUARTERLY;
        case "Semi-annually" -> PeriodEnum.HALF_YEARLY;
        case "Annually" -> PeriodEnum.ANNUAL;
        default -> null;
      };
    } else {
      return null;
    }
  }
}
