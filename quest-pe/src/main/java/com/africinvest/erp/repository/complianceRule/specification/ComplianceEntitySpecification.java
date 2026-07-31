package com.africinvest.erp.repository.complianceRule.specification;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.complianceRule.*;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityRepository;
import com.africinvest.erp.service.impl.ComplianceRule.AfricaInvestReflectionService;
import com.africinvest.utils.constants.RegexConstants;
import jakarta.persistence.Entity;
import jakarta.persistence.criteria.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import org.javers.common.collections.Arrays;
import org.springframework.data.jpa.domain.Specification;

public class ComplianceEntitySpecification<T> implements Specification<T> {

  public static final int BINARY_OPERATOR_ARG_COUNT = 2;

  private final ComplianceEntityRepository entityRepository;
  private final ComplianceRule rule;
  private CriteriaBuilder criteriaBuilder;

  public ComplianceEntitySpecification(ComplianceRule rule,
      ComplianceEntityRepository entityRepository) {
    this.rule = rule;
    this.entityRepository = entityRepository;
  }

  @Override
  public Predicate toPredicate(Root<T> root, CriteriaQuery<?> query,
      CriteriaBuilder criteriaBuilder) {
    init(criteriaBuilder);
    return toPredicateCustom(root, query);
  }

  private void init(CriteriaBuilder criteriaBuilder) {
    this.criteriaBuilder = criteriaBuilder;
  }

  private <V> Predicate toPredicateCustom(From<V, V> root, AbstractQuery<?> query) {
    List<Predicate> predicates = new ArrayList<>();
    for (ComplianceRuleOperand criteria : rule.getOperandsSet()) {
      Predicate predicate;
      if (criteria.getField() instanceof ComplianceEntityCustomField) {
        CustomField customField = ((ComplianceEntityCustomField) criteria.getField()).getCustomField();
        String formName = ((ComplianceEntityCustomField) criteria.getField()).getSubmittedFormName();
        Subquery<Long> customFieldValueSubquery = query.subquery(
            Long.class);
        Root<CustomFieldValue> customFieldValueRoot = customFieldValueSubquery.from(
            CustomFieldValue.class);
        Predicate customFieldValuePredicate = toPredicateCustomSingularCollection(
            customFieldValueRoot,
            customFieldValueSubquery, criteria);
        customFieldValueSubquery.select(criteriaBuilder.count(customFieldValueRoot))
            .where(criteriaBuilder.and(
                customFieldValuePredicate,
                criteriaBuilder.equal(customFieldValueRoot.get("customField").get("id"),
                    customField.getId()),
                criteriaBuilder.equal(root.get(formName).get("id"),
                    customFieldValueRoot.get("submittedForm").get("id"))
            ));
        predicate = criteriaBuilder.greaterThan(customFieldValueSubquery, 0L);
      } else if (criteria.getField().getCollection()) {
        predicate = toPredicateCustomSingularCollection(root, query, criteria);

      } else {
        predicate = toPredicateCustomSingular(root, query, criteria);
      }
      predicates.add(predicate);
    }
    Predicate finalPredicate = criteriaBuilder.and();
    if (predicates.size() > 0) {
      finalPredicate = predicates.get(0);
      for (int i = 0; i < predicates.size() - 1; i++) {
        List<ComplianceRuleOperand> operandList = rule.getOperandsSet().stream().toList();
        if (operandList.get(i).getNextOperandOperation().toString().equals("AND")) {
          finalPredicate = criteriaBuilder.and(finalPredicate, predicates.get(i + 1));

        } else if (operandList.get(i).getNextOperandOperation().toString()
            .equals("OR")) {
          finalPredicate = criteriaBuilder.or(finalPredicate, predicates.get(i + 1));

        }
      }
    }
    return finalPredicate;
  }

  private <V> Predicate toPredicateCustomSingular(Path<V> root, AbstractQuery<?> query,
      ComplianceRuleOperand criteria) {
    Predicate predicate;
    if (criteria.getField().getCalculationClassPath() != null) {
      Subquery<Long> sub = query.subquery(Long.class);
      Path subRoot = sub.from(criteria.getField().getCalculationClass());
      String ClassName = criteria.getField().getFieldOwner().getEntityClass().getSimpleName();
      String joinTerm = ClassName.substring(0, 1).toLowerCase() + ClassName.substring(1);
      sub.select(subRoot.get(joinTerm).get("id"));
      sub.where(createPredicate(criteria, subRoot));
      predicate = (root.get("id").in(sub));
    } else if (criteria.getOperator().getMethodName().equals("typeIs")) {
      if (criteria.getField().getFieldTypeClass().getSimpleName()
          .equals(AfricinvestEntity.class.getSimpleName())) {
        Subquery<Long> sub = query.subquery(Long.class);
        Root subRoot = sub.from(AfricinvestEntitySummary.class);
        String typeIsClassPath = criteria.getField().getTypeIsMapping()
            .get((String) criteria.getResolvedValues().get(0));
        sub.select(subRoot.get("id")).where(criteriaBuilder.equal(subRoot.get("type"),
            AfricaInvestReflectionService.classPathToEnum(typeIsClassPath)));
        if (criteria.getField() instanceof ComplianceEntityCustomField) {
          predicate = getPath(root, criteria).in(sub);
        } else {
          predicate = getPath(root, criteria).get("id").in(sub);
        }
      } else {
        predicate = criteriaBuilder.and();
      }
    } else if (criteria.getOperator().getMethodName().equals("followsRule")) {
      predicate = criteriaBuilder.and();
    } else {
      predicate = createPredicate(criteria, root);
    }
    if (criteria.getSubRule() != null) {
      Predicate subRulePredicate;
      if (criteria.getField() instanceof ComplianceEntityCustomField) {
        subRulePredicate = getPath(root, criteria)
            .in(getSubRuleResultExpression(criteria.getSubRule(), query));
      } else {
        subRulePredicate = getPath(root, criteria).get("id")
            .in(getSubRuleResultExpression(criteria.getSubRule(), query));
      }
      predicate = criteriaBuilder.and(predicate, subRulePredicate);
    }
    return predicate;
  }

  private <V> Path getPath(Path<V> root, ComplianceRuleOperand criteria) {
    if (criteria.getField().getCollection()) {
      return root;
    }
    return getPathFromSearchTerm(root, criteria.getField().getSearchTerm());
  }

  private <V> Predicate toPredicateCustomSingularCollection(From<V, V> root, AbstractQuery<?> query,
      ComplianceRuleOperand criteria) {
    Predicate predicate;
    Subquery<Long> filteredCountQuery = query.subquery(Long.class);
    Root filteredSubRoot = filteredCountQuery.from(root.getJavaType());
    Path fieldRoot = filteredSubRoot.join(criteria.getField().getSearchTerm());
    if (criteria.getField() instanceof ComplianceEntityCustomField) {
      fieldRoot = fieldRoot.get("value");
    }
    Predicate subPredicate = toPredicateCustomSingular(fieldRoot, filteredCountQuery, criteria);
    filteredCountQuery.select(criteriaBuilder.count(fieldRoot));
    filteredCountQuery.where(criteriaBuilder.and(subPredicate, criteriaBuilder.equal(
        filteredSubRoot.get("id"), root.get("id"))));
    Subquery<Long> unfilteredCountQuery = query.subquery(Long.class);
    Root unfilteredSubRoot = unfilteredCountQuery.from(root.getJavaType());
    Path unfilteredFieldRoot = unfilteredSubRoot.join(criteria.getField().getSearchTerm());
    unfilteredCountQuery.select(criteriaBuilder.count(unfilteredFieldRoot));
    unfilteredCountQuery.where(criteriaBuilder.equal(
        unfilteredSubRoot.get("id"), root.get("id")));
    if ("ANY".equals(criteria.getCollectionOperator()) || (criteria.getCollectionOperator() == null
        && criteria.getField() instanceof ComplianceEntityCustomField)) {
      predicate = criteriaBuilder.and(criteriaBuilder.greaterThan(
              filteredCountQuery, 0L),
          criteriaBuilder.isNotEmpty(root.get(criteria.getField().getSearchTerm())));
    } else if ("ALL".equals(criteria.getCollectionOperator())) {

      predicate = criteriaBuilder.and(criteriaBuilder.equal(
              filteredCountQuery, unfilteredCountQuery),
          criteriaBuilder.isNotEmpty(root.get(criteria.getField().getSearchTerm())));
    } else {//GIC participation
      predicate = criteriaBuilder.and(criteriaBuilder.greaterThanOrEqualTo(
              filteredCountQuery, Long.valueOf(criteria.getResolvedValues().size())),
          criteriaBuilder.isNotEmpty(root.get(criteria.getField().getSearchTerm())));

    }

    return predicate;
  }

  private Predicate createPredicate(ComplianceRuleOperand criteria, Path root) {
    Predicate predicate;
    ComplianceEntity entity = null;
    String searchTerm = criteria.getField().getSearchTerm();
    Path attributePath =
        criteria.getField().getCollection()
            || criteria.getField() instanceof ComplianceEntityCustomField
            ? root
            : getPathFromSearchTerm(root, searchTerm);
    if (criteria.getField().getFieldOfEntityType()) {
      entity = entityRepository.findByClassPath(criteria.getField().getFieldType());
    }
    if (criteria.getField() instanceof ComplianceEntityCustomField) {
      List<Object> arguments = criteria.getResolvedValues();
      if (criteria.getField().getFieldOfEntityType()) {
        arguments = arguments.stream().map(map -> ((HashMap) map).get("id"))
            .collect(Collectors.toList());
      } else if (criteria.getField().getFieldType().endsWith(".Date")) {
        arguments = arguments.stream()
            .map(date ->
            {
              if(date=="TODAY")
                return (new Date()).getTime() + "";
              else
                return  ((Date) date).getTime() + "";

            })
                .collect(Collectors.toList());
      } else if (criteria.getField().isEnumField()) {
        arguments = arguments.stream().map(criteria.getField().getEnumValuesMapping()::get)
            .collect(Collectors.toList());
      } else if (criteria.getField().getFieldTypeClass().equals(Boolean.class)) {
        arguments = arguments.stream().map(arg -> (boolean) arg ? "true" : "false")
            .collect(Collectors.toList());
      } else if (criteria.getOperator().getMethodName().equals("like") || criteria.getOperator()
          .getMethodName().equals("notLike")) {
        arguments = arguments.stream().map(arg -> (Object) ("%" + arg + "%")).toList();
      }

      predicate = createSimplePredicate(criteria.getOperator(), attributePath, arguments);
    } else {
      if (criteria.getField().getFieldOfEntityType()) {
        List<String> comparisonFields =
            entity != null ? entity.getComparisonFields() : List.of("id");
        predicate = createPredicateWithComparisonFields(comparisonFields, attributePath,
            criteria.getResolvedValues(), criteria.getOperator());
      } else {
        List<Object> arguments = criteria.getResolvedValues();
        if (criteria.getField().isEnumField()) {
          arguments = arguments.stream()
              .map(arg -> criteria.getField().getEnumMappingFromString((String) arg)).toList();
        } else if (criteria.getOperator().getMethodName().equals("like") || criteria.getOperator()
            .getMethodName().equals("notLike")) {
          arguments = arguments.stream().map(arg -> (Object) ("%" + arg + "%")).toList();
        }
        predicate = createSimplePredicate(criteria.getOperator(), attributePath, arguments);
      }
    }
    return criteria.getOperator().getNegateMethod() ? predicate.not() : predicate;
  }


  private Predicate createSimplePredicate(ComplianceOperator operator, Expression rootExpression,
      List<Object> arguments) {
    Predicate predicate = null;

    if (operator.getRootMethod()) {
      predicate = rootExpression.in(arguments);
    } else if (operator.getArgumentCount() == BINARY_OPERATOR_ARG_COUNT) {
      predicate = createCriteriaBuilderPredicate(criteriaBuilder, operator, rootExpression,
          arguments.get(0), arguments.get(1));
    } else {
      predicate = createCriteriaBuilderPredicate(criteriaBuilder, operator, rootExpression,
          arguments.get(0));
    }
    return predicate;
  }

  private Predicate createCriteriaBuilderPredicate(CriteriaBuilder criteriaBuilder,
      ComplianceOperator complianceOperator, Object... args) {
    Predicate predicate = null;
    try {
      Method criteriaBuildermethod;
      if (complianceOperator.getArgumentCount() == BINARY_OPERATOR_ARG_COUNT) {
        criteriaBuildermethod = CriteriaBuilder.class.getMethod(
            complianceOperator.getMethodName(), Expression.class,
            complianceOperator.getParameterTypeClass(), complianceOperator.getParameterTypeClass());

      } else {
        criteriaBuildermethod = CriteriaBuilder.class.getMethod(
            complianceOperator.getMethodName(), Expression.class,
            complianceOperator.getParameterTypeClass());
      }
      predicate = (Predicate) criteriaBuildermethod.invoke(criteriaBuilder, args);

    } catch (NoSuchMethodException e) {
      throw new RuntimeException(e);
    } catch (InvocationTargetException e) {
      throw new RuntimeException(e);
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
    return predicate;

  }


  private Expression getSubRuleResultExpression(ComplianceRule subRule, AbstractQuery<?> query) {
    ComplianceEntitySpecification specification = new ComplianceEntitySpecification(subRule,
        entityRepository);
    Subquery subquery = query.subquery(Long.class);
    Subquery<Long> sub = query.subquery(Long.class);
    Root subRoot = sub.from(subRule.getScope().getEntityClass());
    sub.select(subRoot.get("id"));
    specification.init(criteriaBuilder);
    Predicate predicate = specification.toPredicateCustom(subRoot, subquery);
    sub.where(predicate);
    return sub;
  }

  private Object getValueFromMap(Object map, String key) {
    HashMap hashMap = (HashMap) map;
    if (hashMap.containsKey(key)) {
      return hashMap.get(key);
    } else {
      return hashMap.get(key + "Dto");
    }
  }

  private Predicate createPredicateWithComparisonFields(List<String> comparisonFields,
      Path attributePath, List<Object> arguments, ComplianceOperator operator) {
    List<Predicate> predicateList = new ArrayList<>();
    if (comparisonFields.size() <= 1) {
      for (String comparisonField : comparisonFields) {
        List<Object> comparisonFieldArguments = arguments.stream()
            .map(value -> getValueFromMap(value, comparisonField)).toList();
        Path comparisonFieldPath = attributePath.get(comparisonField);
        if (pathAttributeOfEntityType(comparisonFieldPath)) {
          List<String> subComparisonFields = getComparisonFields(
              comparisonFieldPath.getJavaType().getCanonicalName());
          predicateList.add(
              createPredicateWithComparisonFields(subComparisonFields, comparisonFieldPath,
                  comparisonFieldArguments, operator));
        } else {
          predicateList.add(createSimplePredicate(operator, attributePath.get(comparisonField),
              comparisonFieldArguments));
        }
      }
      return criteriaBuilder.and(predicateList.toArray(new Predicate[0]));
    } else {
      for (Object value : arguments) {
        Predicate predicate = criteriaBuilder.and();
        for (String comparisonField : comparisonFields) {
          List<Object> comparisonFieldArguments = Arrays.asList(new Object[]{
              getValueFromMap(value, comparisonField)});
          Path comparisonFieldPath = attributePath.get(comparisonField);
          if (pathAttributeOfEntityType(comparisonFieldPath)) {
            List<String> subComparisonFields = getComparisonFields(
                comparisonFieldPath.getJavaType().getCanonicalName());
            predicate = criteriaBuilder.and(predicate,
                createPredicateWithComparisonFields(subComparisonFields, comparisonFieldPath,
                    comparisonFieldArguments, operator));
          } else {
            predicate = criteriaBuilder.and(predicate,
                createSimplePredicate(operator, attributePath.get(comparisonField),
                    comparisonFieldArguments));
          }
        }
        predicateList.add(predicate);
      }
      return criteriaBuilder.or(predicateList.toArray(new Predicate[0]));
    }
  }

  private boolean pathAttributeOfEntityType(Path attributePath) {
    Class attributeClass = attributePath.getJavaType();
    return attributeClass.getDeclaredAnnotation(Entity.class) != null;
  }

  private List<String> getComparisonFields(String entityClassPath) {
    ComplianceEntity entity = entityRepository.findByClassPath(entityClassPath);
    if (entity != null) {
      return entity.getComparisonFields();
    } else {
      return List.of("id");
    }
  }

  private Path getPathFromSearchTerm(Path originalPath, String searchTerm) {
    String[] searchTermList = searchTerm.split(RegexConstants.DOT_SPLIT);
    Path resultPath = originalPath;
    for (String segment : searchTermList) {
      try {
        resultPath = resultPath.get(segment);
      } catch (IllegalArgumentException | IllegalStateException e) {
        throw new IllegalArgumentException(
            "Could not resolve attribute '" + segment + "' on path '"
                + resultPath.getJavaType().getSimpleName()
                + "'. Full searchTerm: '" + searchTerm + "'", e);
      }
    }
    return resultPath;
  }
}
