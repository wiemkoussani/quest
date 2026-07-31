package com.africinvest.erp.service.impl.ComplianceRule;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ComplianceRuleMapper;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.erp.domain.complianceRule.ComplianceEntity;
import com.africinvest.erp.domain.complianceRule.ComplianceEntityField;
import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.domain.complianceRule.ComplianceRuleOperand;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.formBuilder.VisibilityConfiguration;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.complianceRule.ComplianceEntityDto;
import com.africinvest.erp.dto.complianceRule.ComplianceEntityFieldDto;
import com.africinvest.erp.dto.complianceRule.ComplianceEntityFieldFilterDto;
import com.africinvest.erp.dto.complianceRule.ComplianceRuleDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.complianceAlert.ComplianceAlertRepository;
import com.africinvest.erp.repository.complianceRule.*;
import com.africinvest.erp.repository.complianceRule.specification.ComplianceAfricinvestEntitySummarySpecification;
import com.africinvest.erp.repository.complianceRule.specification.ComplianceEntitySpecification;
import com.africinvest.erp.repository.formBuilder.VisibilityConfigurationRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.specification.ComplianceRuleSpecification;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.africinvest.utils.ReflectionService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ComplianceRuleService implements IComplianceRuleService {

  public static final int MAX_RESULTS = 30;
  private static final CalculationKey sectorsCalculationKey = CalculationKey.SECTORS_MODE;
  @Lazy
  public final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final ComplianceEntityRepository complianceEntityRepository;
  private final ComplianceEntityFieldRepository complianceEntityFieldRepository;
  private final ComplianceRuleRepository complianceRuleRepository;
  private final ComplianceRuleOperandRepository complianceRuleOperandRepository;
  private final ApplicationContext context;
  private final EntityManager entityManager;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final GenericRepository genericRepository;
  private final AfricaInvestReflectionService reflectionService;
  private final ParameterRepository parameterRepository;
  private final VisibilityConfigurationRepository visibilityConfigurationRepository;
  private final ComplianceAlertRepository complianceAlertRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final ComplianceRuleMapper complianceRuleMapper;
  private final IQuestConfigService questConfigService;
  private final AIUserRepository aiUserRepository;
  private final SessionBean sessionBean;
  private List<String> searchFields = new ArrayList<>(
      Arrays.asList(
          "label",
          "scope.name",
          "user.firstName",
          "user.lastName",
          "operandsSet.field.fieldName",
          "description")
  );

  public static Predicate addEntityFilters(List<ComplianceEntityFieldFilterDto> filters, CriteriaQuery query,
      CriteriaBuilder criteriaBuilder,
      Root root) {
    if (filters == null) {
      return criteriaBuilder.and();
    }
    List<Predicate> predicates = new ArrayList<>();
    filters.forEach(filter -> {
      try {
        if (filter.getClassName().equals(String.class.getCanonicalName())) {
          predicates.add(
              root.get(filter.getField()).in(filter.getFieldValues())
          );
        } else if (filter.getClassName().equals(boolean.class.getCanonicalName()) || filter.getClassName()
            .equals(Boolean.class.getCanonicalName())) {
          predicates.add(
              root.get(filter.getField()).in(filter.getFieldValues().stream().map(
                  Boolean::valueOf
              ).toList())
          );
        } else {
          Class field = Class.forName(filter.getClassName());
          predicates.add(
              root.get(filter.getField()).in(filter.getFieldValues().stream().map(
                  value -> value.equals("null") ? null : Enum.valueOf(field, value)
              ).toList())
          );
        }

      } catch (ClassNotFoundException e) {
        throw new RuntimeException(e);
      }
    });

    return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
  }

  @Override
  public List<ComplianceEntityDto> getComplianceEntityDtos() {
    return complianceEntityRepository.findByShowEntityTrue().stream()
        .map(complianceRuleMapper::complianceEntityToComplianceEntityDto)
        .collect(Collectors.toList());
  }

  @Override
  public List<ComplianceEntityFieldDto> getComplianceEntityFieldDtos(Long entityId) {
    List<ComplianceEntityField> fields = complianceEntityFieldRepository
        .findByFieldOwnerIdAndShowFieldTrue(entityId);
    if (questConfigService.isApplicableValue(sectorsCalculationKey, CalculationMode.PRIMARY_SECONDARY_SECTOR)) {
      fields = fields.stream()
          .filter(f -> !"Sector (GICS)".equals(f.getFieldName()))
          .collect(Collectors.toList());
    } else if (questConfigService.isApplicableValue(sectorsCalculationKey, CalculationMode.GICS_SECTOR)) {
      fields = fields.stream()
          .filter(f -> !"Primary Sector".equals(f.getFieldName()) && !"Secondary Sector".equals(f.getFieldName()))
          .collect(Collectors.toList());
    }
    return fields.stream()
        .map(complianceRuleMapper::complianceEntityFieldToComplianceEntityFieldDto)
        .collect(Collectors.toList());
  }

  @Transactional
  public ComplianceRule saveRule(ComplianceRule tobeSavedRule) {
    List<ComplianceRuleOperand> ruleOperands = tobeSavedRule.getOperandsSet().stream().toList();
    List<Long> operandIds = ruleOperands.stream().map(ruleOperand -> ruleOperand.getId())
        .filter(id -> id != null).collect(Collectors.toList());
    if (tobeSavedRule.getId() != null) {
      if (operandIds.size() == 0) {
        operandIds.add(-1L); //hibernate bugs
      }
      complianceRuleOperandRepository.deleteByIdNotInAndRuleId(operandIds, tobeSavedRule.getId());
    }
    tobeSavedRule.setOperandsSet(null);
    ComplianceRule rule = complianceRuleRepository.save(tobeSavedRule);
    ruleOperands.forEach(complianceRuleOperand -> complianceRuleOperand.setRule(rule));
    List<ComplianceRuleOperand> complianceRuleOperands = ruleOperands.stream()
        .map(this::saveRuleOperand).collect(Collectors.toList());
    rule.setOperandsSet(complianceRuleOperands.stream().collect(Collectors.toSet()));
    return rule;
  }

  @Override
  @Transactional
  public ComplianceRuleDto saveRule(ComplianceRuleDto ruleDto) {
    ComplianceRule rule = saveRule(complianceRuleMapper.complianceRuleDtoToComplianceRule(ruleDto));
    return complianceRuleMapper.complianceRuleToComplianceRuleDto(rule);
  }

  @Override
  @Transactional
  public ComplianceRuleDto saveRuleModel(ComplianceRuleDto ruleDto) {
    ComplianceRule rule = complianceRuleMapper.complianceRuleDtoToComplianceRule(ruleDto);
    rule.setUser(sessionBean.getUser());
    ComplianceRule saved = saveRule(rule);
    return complianceRuleMapper.complianceRuleToComplianceRuleDto(saved);
  }

  @Transactional
  public ComplianceRuleOperand saveRuleOperand(ComplianceRuleOperand complianceRuleOperand) {
    if (complianceRuleOperand.getSubRule() != null) {
      ComplianceRule rule = saveRule(complianceRuleOperand.getSubRule());
      complianceRuleOperand.setSubRule(rule);
    }
    return complianceRuleOperandRepository.save(complianceRuleOperand);
  }

  @Override
  public ResultListWrapper<ComplianceRuleDto> getRulesPage(PageRequest page,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(searchFields);
    Specification<ComplianceRule> specification = Specification
        .where(new EntitySpecification<>(new ComplianceRuleSpecification(false), specificationConfig));

    Page<ComplianceRule> complianceRules = complianceRuleRepository.findAll(
        specification, page);

    List<ComplianceRuleDto> result = complianceRules
        .map(complianceRuleMapper::complianceRuleToComplianceRuleDto)
        .stream()
        .toList();

    return new ResultListWrapper<>(complianceRules.getTotalElements(), result);
  }

  @Override
  public Set<Long> getNonDeletableRules() {
    return complianceRuleRepository.getNonDeletableComplianceRuleIds();
  }

  @Override
  public <T, R> ResultListWrapper<R> applyRulePageByIdWithConvertion(Long id,
      PageRequest pageRequest, boolean applyAccessRights) {
    ComplianceRule rule = complianceRuleRepository.findById(id).get();
    ResultListWrapper<T> resultListWrapper = applyRulePageById(id, pageRequest, applyAccessRights);
    List<R> result = resultListWrapper.getResults().stream()
        .map(obj -> (R) applyConverterMethod(rule.getScope(), obj)).toList();
    return new ResultListWrapper<R>(resultListWrapper.getCount(), result);
  }

  public <T> ResultListWrapper<T> applyRulePageById(Long id, PageRequest pageRequest, boolean applyAccessRights) {

    ComplianceRule rule = complianceRuleRepository.findById(id).get();
    Specification<T> spec = new ComplianceEntitySpecification<T>(rule,
        complianceEntityRepository);
    if (applyAccessRights) {
      spec = spec.and(getAccessRightsSpecification(rule));
    }
    Class entityClass = rule.getScope().getEntityClass();
    Long count = genericRepository.count(spec, entityClass);
    List<T> result = genericRepository.findBySpecAndId(spec, pageRequest, entityClass);
    return new ResultListWrapper<>(count, result);
  }

  public Specification getAccessRightsSpecification(ComplianceRule rule) {
    Class clazz = rule.getScope().getEntityClass();
    if (clazz == Company.class) {
      return accessRightsSpecificationService.getCompaniesSpecification(PrivilegeLevelsConstants.LIST_ACCESS);
    }
    if (clazz == Contact.class) {
      return accessRightsSpecificationService.getContactSpecification(PrivilegeLevelsConstants.LIST_ACCESS);
    }
    if (clazz == Deal.class) {
      return accessRightsSpecificationService.getDealSpecification(PrivilegeLevelsConstants.LIST_ACCESS);
    }
    if (clazz == Fund.class) {
      return accessRightsSpecificationService.getFundSpecification(PrivilegeLevelsConstants.LIST_ACCESS);
    }
    if (clazz == Investor.class) {
      return accessRightsSpecificationService.getInvestorSpecification(PrivilegeLevelsConstants.LIST_ACCESS);
    }
    if (clazz == InvestorVehicle.class) {
      return accessRightsSpecificationService.getInvestorVehicleSpecification(PrivilegeLevelsConstants.LIST_ACCESS);
    }
    if (clazz == Activity.class) {
      return accessRightsSpecificationService.getActivityAccessRightsSpecification(true);
    }
    if (clazz == CommitteeMeeting.class) {
      return accessRightsSpecificationService.getCommitteeMeetingSpecification();
    }
    return Specification.where(null);
  }

  @Override
  public List<AfricinvestEntityDto> getEntities(String classPath, String partialName) {
    ComplianceEntity complianceEntity = complianceEntityRepository.findByClassPath(classPath);
    if (complianceEntity == null) {
      throw new RuntimeException("Annotate Class " + classPath + " with RuleEntity Annotation");
    }
    if (complianceEntity.getExtendsAfricinvestEntity()) {
      return getAfricinvestEntities(Arrays.asList(classPath), partialName, new ArrayList<>());
    } else {
      return getNonAfricinvestEntities(complianceEntity.getEntityClass(), partialName,
          complianceEntity.getNameAttribute(),
          complianceEntity.getNameAttributeOfTypeString(), new ArrayList<>()).stream()
          .map(o -> reflectionService.toAfricainvestEntityDtoBasic(o,
              complianceEntity.getNameAttribute())).toList();
    }

  }

  @Override
  public Set<AfricinvestEntityDto> getEntitiesById(String classPath, Collection<Long> ids) {
    ComplianceEntity complianceEntity = complianceEntityRepository.findByClassPath(classPath);
    if (complianceEntity == null) {
      throw new RuntimeException("Annotate Class " + classPath + " with RuleEntity Annotation");
    }
    if (complianceEntity.getExtendsAfricinvestEntity()) {
      return getAfricinvestEntitiesById(Arrays.asList(classPath), ids).stream()
          .collect(Collectors.toSet());
    } else {
      return (Set<AfricinvestEntityDto>) getNonAfricinvestEntitiesById(
          complianceEntity.getEntityClass(), ids).stream()
          .map(o -> reflectionService.toAfricainvestEntityDtoBasic(o,
              complianceEntity.getNameAttribute())).collect(Collectors.toSet());
    }

  }

  @Deprecated
  @Override
  public List<AfricinvestEntityDto> getNonAfricinvestEntities(List<String> classPathList,
      String partialName, boolean namedWithString, String entityName, List<ComplianceEntityFieldFilterDto> filters) {
    return classPathList.stream().map(classPath -> {
          try {
            return getNonAfricinvestEntities(Class.forName(classPath), partialName, entityName,
                namedWithString, filters);
          } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
          }
        }).flatMap(List::stream)
        .map(o -> reflectionService.toAfricainvestEntityDtoBasic(o, entityName)).toList();
  }

  private List getNonAfricinvestEntities(Class clazz, String searchString, String attributeName,
      boolean namedWithString, List<ComplianceEntityFieldFilterDto> filters) {
    boolean hasActiveField = Arrays
        .stream(clazz.getDeclaredFields())
        .anyMatch(subField -> subField.getName().equals("active")
        );
    List<Predicate> predicates = new ArrayList<>();
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    CriteriaQuery query = criteriaBuilder.createQuery(clazz);
    Root root = query.from(clazz);
    query.select(root);
    if (namedWithString) {
      Path namePath = root.get(attributeName);
      predicates.add(criteriaBuilder.like(namePath, "%" + searchString + "%"));
    } else {
      Subquery<Long> subquery = query.subquery(Long.class);
      Root<AfricinvestEntitySummary> summaryRoot = subquery.from(AfricinvestEntitySummary.class);
      subquery.select(summaryRoot.get("id"));
      Path namePath = summaryRoot.get("name");
      subquery.where(criteriaBuilder.like(namePath, "%" + searchString + "%"));
      predicates.add(root.get(attributeName).get("id").in(subquery));
    }
    predicates.add(addEntityFilters(filters, query, criteriaBuilder, root));
    if (hasActiveField) {
      predicates.add(criteriaBuilder.equal(root.get("active"), true));
    }
    query.where(criteriaBuilder.and(predicates.toArray(new Predicate[0])));
    List result = entityManager.createQuery(query).setMaxResults(MAX_RESULTS).getResultList();
    return result;
  }

  private List getNonAfricinvestEntitiesById(Class clazz, Collection<Long> ids) {
    boolean hasActiveField = Arrays
        .stream(clazz.getDeclaredFields())
        .anyMatch(subField -> subField.getName().equals("active")
        );

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    CriteriaQuery query = criteriaBuilder.createQuery(clazz);
    Root root = query.from(clazz);
    query.select(root);
    Predicate predicate = root.get("id").in(ids);
    if (hasActiveField) {
      predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("active"), true));
    }
    query.where(predicate);
    List result = entityManager.createQuery(query).setMaxResults(MAX_RESULTS).getResultList();
    return result;
  }


  @Override
  public List<AfricinvestEntityDto> getAfricinvestEntities(List<String> entityClassPaths,
      String partialName, List<ComplianceEntityFieldFilterDto> filters) {
    List<AfricinvestEntityEnumType> entityTypes = entityClassPaths.stream()
        .map(AfricaInvestReflectionService::classPathToEnum).toList();
    ComplianceAfricinvestEntitySummarySpecification specification = new ComplianceAfricinvestEntitySummarySpecification(entityTypes,
        partialName, filters);
    List<AfricinvestEntitySummary> result = africinvestEntitySummaryRepository.findAll(
        specification);
    return result.stream()
        .map(africinvestEntityMapper::africinvestEntitySummaryToAfricinvestEntityDto).toList();
  }

  private List<AfricinvestEntityDto> getAfricinvestEntitiesById(List<String> entityClassPaths,
      Collection<Long> ids) {
    List<AfricinvestEntityEnumType> entityTypes = entityClassPaths.stream()
        .map(AfricaInvestReflectionService::classPathToEnum).toList();
    List<AfricinvestEntitySummary> result = africinvestEntitySummaryRepository.findByIdInAndTypeInAndActiveTrue(
        ids, entityTypes);
    return result.stream()
        .map(africinvestEntityMapper::africinvestEntitySummaryToAfricinvestEntityDto).toList();
  }


  public Object applyConverterMethod(ComplianceEntity entity, Object o) {
    if (entity.getConverterMethodName() == null || entity.getConverterClassPath() == null) {
      return o;
    }
    Object result = null;
    try {
      Class converterClass = Class.forName(entity.getConverterClassPath());
      Method convertionMethod = converterClass.getMethod(entity.getConverterMethodName(),
          entity.getEntityClass());
      result = convertionMethod.invoke(context.getBean(converterClass), o);

    } catch (ClassNotFoundException e) {
      throw new RuntimeException(e);
    } catch (NoSuchMethodException e) {
      throw new RuntimeException(e);
    } catch (InvocationTargetException e) {
      throw new RuntimeException(e);
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
    return result;
  }

  @Override
  public ComplianceEntityDto getComplianceEntityUsingTypeIsName(Long EntityFieldId,
      String typeIsEntityName) {
    ComplianceEntityField field = complianceEntityFieldRepository.getReferenceById(EntityFieldId);
    String classPath = field.getTypeIsMapping().get(typeIsEntityName);
    return getComplianceEntityUsingClassPath(classPath);
  }


  @Override
  public ComplianceEntityDto getComplianceEntityUsingClassPath(String entityClassPath) {
    ComplianceEntity entity = complianceEntityRepository.findByClassPath(entityClassPath);
    return complianceRuleMapper.complianceEntityToComplianceEntityDto(entity);

  }

  @Override
  public ComplianceEntityDto getComplianceEntityUsingEnum(AfricinvestEntityEnumType enumValue) {
    String classPath = AfricaInvestReflectionService.enumToClass(enumValue).getCanonicalName();
    return getComplianceEntityUsingClassPath(classPath);
  }

  @Override
  public List<AfricinvestEntityDto> getAfricinvestEntitiesByIds(List<Long> valueIds) {
    return africinvestEntityMapper.africinvestEntitySummaryListToAfricinvestEntityDtoList(
        africinvestEntitySummaryRepository.findAllByIdIn(valueIds));
  }


  @Transactional
  @Override
  public boolean deleteRule(Long ruleId) {
    if (!complianceRuleRepository.canDelete(ruleId)) {
      return false;
    }
    List<VisibilityConfiguration> configurations = visibilityConfigurationRepository.findByVisibilityRuleId(
        ruleId);
    configurations.stream().forEach(
        config -> config.setVisibilityRule(null)
    );
    visibilityConfigurationRepository.saveAll(configurations);
    complianceRuleRepository.deleteById(ruleId);
    return true;
  }

  @Override
  public List<AfricinvestEntityDto> getParameters(String partialName,
      List<ParameterTypeEnum> parameterTypes) {
    return parameterRepository.findByValueLikeAndTypeInAndActiveTrue("%" + partialName + "%",
            parameterTypes)
        .stream()
        .map(parameter -> AfricinvestEntityDto.builder().id(parameter.getId())
            .name(parameter.getValue()).build())
        .collect(Collectors.toList());
  }

  @Override
  public ResultListWrapper<ComplianceRuleDto> getRulesPage(int page, int itemPerPage, String scope,
      String partialName) {
    partialName = "%" + partialName + "%";
    String classPath = AfricaInvestReflectionService.enumToClass(
        AfricinvestEntityEnumType.valueOf(scope)).getCanonicalName();
    Page<ComplianceRule> complianceRules = complianceRuleRepository.findByIsSubRuleIsFalseAndLabelLikeAndScopeClassPath(
        partialName, classPath, PageRequest.of(page - 1, itemPerPage));
    List<ComplianceRuleDto> result = complianceRules.map(
        complianceRuleMapper::complianceRuleToComplianceRuleDto).stream().toList();
    return new ResultListWrapper<>(complianceRules.getTotalElements(), result);

  }

  @Override
  public ResultListWrapper<ComplianceRuleDto> getRulesPageByNameAndScopeId(int page,
      int itemPerPage, Long scopeId, String partialName) {
    partialName = "%" + partialName + "%";
    Page<ComplianceRule> complianceRules = complianceRuleRepository.findByIsSubRuleIsFalseAndLabelLikeAndScopeId(
        partialName, scopeId, PageRequest.of(page - 1, itemPerPage));
    List<ComplianceRuleDto> result = complianceRules.map(
        complianceRuleMapper::complianceRuleToComplianceRuleDto).stream().toList();
    return new ResultListWrapper<>(complianceRules.getTotalElements(), result);

  }

  @Override
  public List<ComplianceRuleDto> getRulesByScopeAndLabel(String scope, String partialName) {
    String label = "%" + partialName + "%";
    String classPath = AfricaInvestReflectionService.enumToClass(
        AfricinvestEntityEnumType.valueOf(scope)).getCanonicalName();

    List<ComplianceRule> complianceRules = complianceRuleRepository.findByIsSubRuleIsFalseAndLabelLikeAndScopeClassPath(
        label, classPath);
    List<ComplianceRuleDto> result = complianceRules.stream().map(
        complianceRuleMapper::complianceRuleToComplianceRuleDto).collect(Collectors.toList());
    return result;
  }

  @Override
  public List<ComplianceEntityFieldDto> getAlertRoleFieldWithScopeId(
      Long id) {
    return complianceEntityFieldRepository.findByFieldOwnerIdAndAlertRoleFieldTrueAndShowFieldTrue(id).stream()
        .map(complianceRuleMapper::complianceEntityFieldToComplianceEntityFieldDto).toList();
  }

  @Override
  @Transactional
  public <T> List<T> applyRuleByComplianceAlertId(Long id) {
    ComplianceAlert alert = complianceAlertRepository.findById(id).get();
    Collection<Long> Ids = alert.getMonitoringTargets();
    List<T> result = genericRepository.applyRuleWithRestriction(alert.getRule(),
        alert.getMonitoringTargetingType(), Ids);
    return result;
  }

  @Transactional
  public <T> List<T> applyRule(ComplianceRule rule) {
    ComplianceEntitySpecification<T> spec = new ComplianceEntitySpecification<T>(rule,
        complianceEntityRepository);
    Class entityClass = rule.getScope().getEntityClass();
    List<T> result = genericRepository.findBySpecAndId(spec, entityClass);
    return result;
  }

  @Transactional
  public <T> List<T> applyRuleForEntityId(ComplianceRule rule, Long entityId) {
    ComplianceEntitySpecification<T> spec = new ComplianceEntitySpecification<T>(rule,
        complianceEntityRepository);
    Class entityClass = rule.getScope().getEntityClass();
    List<T> result = genericRepository.findBySpecAndId(spec, entityClass, entityId);
    return result;
  }

  @Transactional
  public <T> Set<Long> getIdsFromRule(ComplianceRule rule) {
    ComplianceEntitySpecification<T> spec = new ComplianceEntitySpecification<T>(rule,
        complianceEntityRepository);
    Class entityClass = rule.getScope().getEntityClass();
    return new HashSet<>(genericRepository.findIdsBySpec(spec, entityClass));
  }

  @Transactional
  public Boolean isEntityIdInRuleScope(ComplianceRule rule, Long entityId) {
    Set<Long> idSet;
    Class aClass = rule.getScope().getEntityClass();

    idSet = applyRuleForEntityId(rule, entityId).stream()
        .map(o -> (Long) ReflectionService.applyMethod(o, "getId", aClass))
        .collect(Collectors.toSet());
    return idSet.contains(entityId);
  }

}
