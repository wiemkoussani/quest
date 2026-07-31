package com.africinvest.erp.service.ComplianceRule;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.complianceRule.ComplianceEntityDto;
import com.africinvest.erp.dto.complianceRule.ComplianceEntityFieldDto;
import com.africinvest.erp.dto.complianceRule.ComplianceEntityFieldFilterDto;
import com.africinvest.erp.dto.complianceRule.ComplianceRuleDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

public interface IComplianceRuleService {

  @Transactional
  ComplianceRuleDto saveRule(ComplianceRuleDto ruleDto);

  @Transactional
  ComplianceRuleDto saveRuleModel(ComplianceRuleDto ruleDto);

  @Transactional
  boolean deleteRule(Long ruleId);

  ComplianceEntityDto getComplianceEntityUsingClassPath(String entityClassPath);


  List<AfricinvestEntityDto> getParameters(String partialName, List<ParameterTypeEnum> parameterTypes);

  ResultListWrapper<ComplianceRuleDto> getRulesPage(int page, int itemPerPage, String scope, String partialName);

  ResultListWrapper<ComplianceRuleDto> getRulesPageByNameAndScopeId(int page, int itemPerPage, Long scopeId, String partialName);

  List<ComplianceRuleDto> getRulesByScopeAndLabel(String scope, String partialName);

  List<ComplianceEntityFieldDto> getAlertRoleFieldWithScopeId(
      Long id);

  ResultListWrapper<ComplianceRuleDto> getRulesPage(PageRequest page,
      SpecificationConfig specificationConfig);

  List<ComplianceEntityFieldDto> getComplianceEntityFieldDtos(Long entityId);

  List<ComplianceEntityDto> getComplianceEntityDtos();


  Set<Long> getNonDeletableRules();


  List<AfricinvestEntityDto> getNonAfricinvestEntities(List<String> classPathList,
      String partialName, boolean namedWithString, String entityName, List<ComplianceEntityFieldFilterDto> filters);


  List<AfricinvestEntityDto> getAfricinvestEntities(List<String> entityClassPaths,
      String partialName, List<ComplianceEntityFieldFilterDto> filters);

  ComplianceEntityDto getComplianceEntityUsingTypeIsName(Long EntityFieldId,
      String typeIsEntityName);

  List<AfricinvestEntityDto> getEntities(String classPath, String partialName);

  <T> List<T> applyRuleByComplianceAlertId(Long id);

  public <T, R> ResultListWrapper<R> applyRulePageByIdWithConvertion(Long id,
      PageRequest pageRequest, boolean applyAccessRights);

  public Set<AfricinvestEntityDto> getEntitiesById(String classPath, Collection<Long> ids);

  ComplianceEntityDto getComplianceEntityUsingEnum(AfricinvestEntityEnumType enumValue);

  List<AfricinvestEntityDto> getAfricinvestEntitiesByIds(List<Long> valueIds);

}
