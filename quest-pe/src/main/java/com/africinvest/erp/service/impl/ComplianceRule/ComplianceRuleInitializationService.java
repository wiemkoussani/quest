package com.africinvest.erp.service.impl.ComplianceRule;

import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.complianceRule.*;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.CustomForm;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.CustomFieldTypeEnum;
import com.africinvest.erp.enumerations.SearchableEntityEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityCustomFieldRepository;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityFieldRepository;
import com.africinvest.erp.repository.complianceRule.ComplianceEntityRepository;
import com.africinvest.erp.repository.complianceRule.ComplianceOperatorRepository;
import com.africinvest.erp.repository.formBuilder.CustomFieldRepository;
import com.africinvest.utils.annotations.*;
import com.africinvest.utils.constants.RegexConstants;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.Entity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.text.WordUtils;
import org.reflections.Reflections;
import org.reflections.util.ClasspathHelper;
import org.reflections.util.ConfigurationBuilder;
import org.reflections.util.FilterBuilder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ComplianceRuleInitializationService {

  public static final int CLASSES_LENGTH = 2;
  public static final int ARGUMENT_COUNT = 2;
  public static List<Class<?>> entityClasses;

  public static List<Class<?>> ruleEntityClasses;

  static {
    Reflections reflections = new Reflections(new ConfigurationBuilder()
        .setUrls(ClasspathHelper.forClassLoader())
        .filterInputsBy(new FilterBuilder().include(".*com\\.africinvest\\.erp\\.domain.*"))
    );

    entityClasses = reflections
        .getTypesAnnotatedWith(Entity.class, true)
        .stream()
        .toList();

    ruleEntityClasses = reflections
        .getTypesAnnotatedWith(RuleEntity.class, true)
        .stream()
        .toList();
  }

  private final boolean init = true;
  private final boolean generateTableNamingFiles = Boolean.parseBoolean(
      System.getProperty("database.generateTableNamingFiles.enabled", String.valueOf(false)));
  private final List<String> SimpleParameterMethods = Arrays.asList("equal", "notEqual",
      "greaterThan", "greaterThanOrEqualTo", "lessThan", "lessThanOrEqualTo", "like", "notLike");
  private final List<String> specialOperators = Arrays.asList("typeIs", "followsRule");
  private final List<Class> specialNamedClasses = Arrays.asList(Parameter.class, Location.class, GICS.class);
  private final ComplianceEntityRepository complianceEntityRepository;
  private final ComplianceOperatorRepository complianceOperatorRepository;
  private final ComplianceEntityFieldRepository complianceEntityFieldRepository;
  private final CustomFieldRepository customFieldRepository;
  private final ComplianceEntityCustomFieldRepository complianceEntityCustomFieldRepository;
  List<ComplianceEntity> complianceEntities = new ArrayList<>();
  List<ComplianceOperator> operators = new ArrayList<>();
  ComplianceOperator followsRuleOperator = null;
  ComplianceOperator typeIsOperator = null;

  private static void initFieldFilters(Class fieldClass, RuleField ruleField, ComplianceEntityField complianceEntityField) {
    Class finalFieldClass = fieldClass.equals(AfricinvestEntity.class) ? AfricinvestEntitySummary.class : fieldClass;
    Arrays.stream(ruleField.filter()).forEach(filter -> {
      String fieldType = Arrays.stream(finalFieldClass.getDeclaredFields())
          .filter(subField -> subField.getName().equals(filter.field()))
          .map(subField -> subField.getType().getCanonicalName())
          .findFirst()
          .orElse(null);

      complianceEntityField.getFilters().add(new ComplianceEntityFieldFilter(filter.field(), fieldType, filter.values()));
    });
  }

  @PostConstruct
  public void init() {
    if (init && !generateTableNamingFiles) {
      complianceEntities = complianceEntityRepository.findAllEager();
      operators = initOperators();
      typeIsOperator = operators
          .stream()
          .filter(operator -> operator.getMethodName().equals("typeIs"))
          .findFirst()
          .get();
      followsRuleOperator = operators
          .stream()
          .filter(operator -> operator.getMethodName().equals("followsRule"))
          .findFirst()
          .get();
      addEntitiesAndFields();
    }
  }

  private void addEntitiesAndFields() {
    List<ComplianceEntity> complianceEntities = ruleEntityClasses
        .stream()
        .map(this::generateAndSaveComplianceEntity)
        .toList();

    complianceEntities.forEach(this::generateAndSaveComplianceEntityFields);

  }

  private ComplianceEntity generateAndSaveComplianceEntity(Class clazz) {
    ComplianceEntity complianceEntity = new ComplianceEntity();
    RuleEntity ruleEntity = (RuleEntity) clazz.getAnnotation(RuleEntity.class);

    complianceEntity.setName(ruleEntity.name().equals("")
        ? camelOrPascalCaseToPresentationString(clazz.getCanonicalName())
        : ruleEntity.name());
    complianceEntity.setShowEntity(ruleEntity.show());
    complianceEntity.setClassPath(clazz.getCanonicalName());
    String nameAttribute = ruleEntity.attributeName();
    complianceEntity.setExtendsAfricinvestEntity(AfricinvestEntity.class.isAssignableFrom(clazz));
    complianceEntity.setNameAttribute(nameAttribute);
    complianceEntity.setNameAttributeOfTypeString(
        Arrays
            .stream(clazz.getDeclaredFields())
            .anyMatch(subField -> subField.getName().equals(nameAttribute)
                && subField.getType().getName().equals(String.class.getName())
            )
    );

    if (ruleEntity.converter().converterFunctionName().equals("")) {
      complianceEntity.setConverterClassPath(null);
      complianceEntity.setConverterMethodName(null);
    } else {
      complianceEntity.setConverterClassPath(
          ruleEntity.converter().converterClass().getCanonicalName());
      complianceEntity.setConverterMethodName(ruleEntity.converter().converterFunctionName());
    }
    complianceEntity.setComparisonFields(Arrays.stream(ruleEntity.comparisonFields()).toList());
    complianceEntity = updateComplianceEntity(complianceEntity);
    return complianceEntityRepository.save(complianceEntity);
  }

  public List<ComplianceOperator> initOperators() {
    List<Method> methods = Arrays
        .stream(CriteriaBuilder.class.getDeclaredMethods())
        .filter(this::isValidMethod)
        .toList();
    List<ComplianceOperator> operators = methods
        .stream()
        .map(this::generateFromMethod)
        .collect(Collectors.toList());
    operators.add(generateInOperator(false));
    operators.add(generateInOperator(true));
    operators.add(generateBetweenOperator(false));
    operators.add(generateBetweenOperator(true));
    operators.add(generateFollowsRuleOperator());
    operators.add(generateTypeIsOperator());
    List<ComplianceOperator> originalComplianceOperators = complianceOperatorRepository.findAll();
    operators.forEach(operator -> updateOperator(operator, originalComplianceOperators));
    return complianceOperatorRepository.saveAll(operators);
  }

  private ComplianceOperator generateFromMethod(Method method) {

    ComplianceOperator operator = new ComplianceOperator();
    operator.setMultiple(false);
    operator.setNegateMethod(false);
    operator.setMethodName(method.getName());
    operator.setName(method.getName());
    operator.setParameterTypeClass(
        Arrays
            .stream(method.getParameterTypes())
            .filter(aClass -> aClass != Expression.class)
            .findFirst()
            .get()
    );
    operator.setRootMethod(false);
    operator.setArgumentCount(method.getParameterTypes().length - 1);
    return operator;
  }

  private boolean isValidMethod(Method method) {
    return isSimpleParameterMethod(method);
  }

  private boolean isSimpleParameterMethod(Method method) {
    Class[] classes = method.getParameterTypes();
    return Arrays
        .stream(classes)
        .filter(aClass -> aClass != Expression.class)
        .toList()
        .size() == 1
        && classes.length == CLASSES_LENGTH
        && SimpleParameterMethods.contains(method.getName());
  }

  private List<ComplianceEntityField> generateAndSaveComplianceEntityFields(
      ComplianceEntity complianceEntity
  ) {

    Class entityClass = complianceEntity.getEntityClass();
    List<ComplianceEntityField> complianceEntityFields = new ArrayList<>();
    List<ComplianceEntityCustomField> complianceEntityCustomFields = new ArrayList<>();

    RuleEntity ruleEntity = (RuleEntity) entityClass.getAnnotation(RuleEntity.class);
    if (ruleEntity.getInheritingFields()) {
      Class superClass = entityClass.getSuperclass();
      complianceEntityFields
          .addAll(
              Arrays
                  .stream(superClass.getDeclaredFields())
                  .filter(field -> field.getDeclaredAnnotation(RuleField.class) != null && field.getDeclaredAnnotation(RuleField.class)
                      .isInherited())
                  .map(field -> generateEntityField(field, null, complianceEntity))
                  .toList());
    }

    complianceEntityFields
        .addAll(
            Arrays
                .stream(entityClass.getDeclaredFields())
                .filter(field -> field.getDeclaredAnnotation(RuleField.class) != null)
                .map(field -> generateEntityField(field, null, complianceEntity))
                .toList());

    complianceEntityFields
        .addAll(
            Arrays
                .stream(entityClass.getDeclaredFields())
                .filter(field -> field.getDeclaredAnnotation(VirtualField.class) != null)
                .map(field -> generateVirtualField(field, complianceEntity))
                .flatMap(Collection::stream)
                .toList());

    CalculatedEntity calculatedEntity =
        (CalculatedEntity) entityClass.getDeclaredAnnotation(CalculatedEntity.class);
    if (calculatedEntity != null) {
      Class calculationClass = calculatedEntity.calculatedValuesClass();
      complianceEntityFields
          .addAll(
              Arrays
                  .stream(calculationClass.getDeclaredFields())
                  .filter(field -> field.getType().getDeclaredAnnotation(Entity.class) == null)
                  .map(field -> generateEntityField(field, calculationClass, complianceEntity))
                  .toList());
    }

    SubModuleScopeEnum[] scopes =
        ((RuleEntity) entityClass.getAnnotation(RuleEntity.class)).customFieldScopes();
    complianceEntityCustomFields.addAll(generateCustomFields(complianceEntity, scopes));

    complianceEntityFields = complianceEntityFields
        .stream()
        .map(field -> updateComplianceEntityField(field, complianceEntity))
        .toList();
    complianceEntityCustomFields
        .forEach(field -> updateComplianceEntityCustomField(field, complianceEntity));

    List<ComplianceEntityField> result = new ArrayList<>();
    result.addAll(complianceEntityFieldRepository.saveAll(complianceEntityFields));
    result.addAll(complianceEntityCustomFieldRepository.saveAll(complianceEntityCustomFields));
    List<Long> fields = complianceEntityFields.stream().map(ComplianceEntityField::getId).toList();
    ComplianceEntity oldComplianceEntity = getComplianceEntityById(complianceEntity.getId());
    if (oldComplianceEntity != null) {
      List<ComplianceEntityField> toBeRemoved = oldComplianceEntity
          .getComplianceEntityFields().stream()
          .filter(field -> !(field instanceof ComplianceEntityCustomField))
          .filter(field -> !fields.contains(field.getId()))
          .peek(field -> field.setShowField(false)).collect(Collectors.toList());
      complianceEntityFieldRepository.saveAll(toBeRemoved);

    }

    return result;
  }

  private Collection<ComplianceEntityCustomField> generateCustomFields(
      ComplianceEntity complianceEntity, SubModuleScopeEnum[] scopes) {
    if (scopes.length == 0) {
      return new ArrayList<>();
    }
    List<SubModuleScopeEnum> subModuleScopeEnums = Arrays.stream(scopes).toList();
    List<ComplianceEntityCustomField> fields = new ArrayList<>();
    subModuleScopeEnums.forEach(
        scope -> fields.addAll(generateCustomFields(complianceEntity, scope)));
    return fields;
  }

  private Collection<ComplianceEntityCustomField> generateCustomFields(
      ComplianceEntity complianceEntity, SubModuleScopeEnum scope) {
    List<CustomField> customFields = customFieldRepository.findByParentFieldSetCustomFormEntityScopeIn(
        Collections.singletonList(scope));
    List<ComplianceEntityCustomField> fields = customFields
        .stream()
        .filter(customField -> getCustomFieldType(customField) != null)
        .map(customField ->
            customFieldToComplianceEntityCustomField(
                customField,
                complianceEntity,
                scope
            )
        )
        .collect(Collectors.toList());
    return fields;
  }

  public void customFormToComplianceEntityCustomFields(CustomForm cForm) {

    this.complianceEntities = complianceEntityRepository.findAllEager();
    //Find the Classes that are annotated with RuleEntity and filter them by custom-form scope.
    Optional<Class<?>> first = ruleEntityClasses
        .stream()
        .filter(clazz -> {
          RuleEntity ruleEntity = clazz.getAnnotation(RuleEntity.class);
          return Arrays
              .asList(ruleEntity.customFieldScopes())
              .contains(cForm.getEntityScope());
        })
        .findFirst();

    if (first.isPresent()) {
      ComplianceEntity complianceEntity =
          getComplianceEntityByClassPath(first.get().getCanonicalName());

      List<CustomField> customFieldList = new ArrayList<>();
      cForm.getFieldSets().forEach(fs -> customFieldList.addAll(fs.getFields()));

      List<ComplianceEntityCustomField> complianceEntityCustomFields = customFieldList
          .stream()
          .filter(customField -> getCustomFieldType(customField) != null)
          .map(customField ->
              customFieldToComplianceEntityCustomField(
                  customField,
                  complianceEntity,
                  cForm.getEntityScope()
              )
          )
          .toList();

      complianceEntityCustomFields.forEach(complianceCustomField ->
          updateComplianceEntityCustomField(complianceCustomField, complianceEntity)
      );

      complianceEntityCustomFieldRepository.saveAll(complianceEntityCustomFields);

    }
  }

  private ComplianceEntityCustomField customFieldToComplianceEntityCustomField(
      CustomField customField, ComplianceEntity complianceEntity, SubModuleScopeEnum scope) {
    ComplianceEntityCustomField field = new ComplianceEntityCustomField();
    field.setFieldName(customField.getFieldName());
    field.setSearchTerm("values");
    switch (scope) {
      case EXIT_OUTLOOK -> field.setSubmittedFormName("submittedCustomFields");
      case KEY_FIGURES -> field.setSubmittedFormName("customKeyFigures");
      case VALUATION_AT_ENTRY -> field.setSubmittedFormName("customValuationAtEntry");
      case OTHER_DEAL_INFO -> field.setSubmittedFormName("customDealInfo");
      default -> field.setSubmittedFormName("submittedForm");

    }
    field.setFieldOfEntityType(customField.getFieldType().equals(CustomFieldTypeEnum.search));
    field.setEntityFieldTypesClasses(customField
        .getRelatedTo()
        .stream()
        .map(this::searchableEntityEnumToClass)
        .collect(Collectors.toList())
    );
    field.setFieldTypeClass(getCustomFieldType(customField));
    field.setCollection(getCustomFieldCollection(customField));
    field.setShowField(true);
    field.setCalculationClassPath(null);
    field.setFieldOwner(complianceEntity);
    field.setFieldTypeExtendsAfricinvest(
        AfricinvestEntity.class.isAssignableFrom(field.getFieldTypeClass()));
    if (field.getFieldTypeClass().equals(Enum.class)) {
      customField
          .getOptions()
          .stream()
          .forEach(fieldOption -> field
              .getEnumValuesMapping()
              .put(fieldOption.getOptionName(), fieldOption.getId() + "")
          );
    }
    if (field.getFieldOfEntityType()) {
      HashMap<String, String> typeIsMapping = new HashMap<String, String>();
      field.getEntityFieldTypesClasses()
          .forEach(clazz -> typeIsMapping.put(clazz.getSimpleName(), clazz.getCanonicalName()));
      field.setTypeIsMapping(typeIsMapping);
      field.getFieldOperators().add(typeIsOperator);
    }
    field.setNamedEntityWithAfricinvest(false);
    field.setNamedEntityWithString(false);
    field.setEntityName("name");
    field.setCustomField(customField);
    field.getFieldOperators()
        .addAll(operators
            .stream()
            .filter(operator -> compatibleOperator(operator, field))
            .collect(Collectors.toList())
        );
    if (field.getFieldOfEntityType()) {
      field.getFieldOperators().add(followsRuleOperator);
    }
    field.setAlertRoleField(false);

    return field;
  }

  private Boolean getCustomFieldCollection(CustomField customField) {
    return switch (customField.getFieldType()) {
      case text, email, phone, number, textarea, date, dropdown, radio, checkbox, file -> false;
      case multi_select, multi_text, search -> true;
      default -> null;
    };
  }

  private Class getCustomFieldType(CustomField customField) {

    return switch (customField.getFieldType()) {
      case textarea, email, phone, text, multi_text -> String.class;
      case number -> Float.class;
      case date -> Date.class;
      case dropdown, multi_select, radio -> Enum.class;
      case search -> AfricinvestEntity.class;
      case checkbox -> Boolean.class;
      default -> null;
    };
  }

  private Class<?> searchableEntityEnumToClass(SearchableEntityEnum entityEnum) {
    return switch (entityEnum) {
      case SPV -> SPV.class;
      case FUND -> Fund.class;
      case COMPANY -> Company.class;
      case CONTACT -> Contact.class;
      case FUNDRAISING -> FundRaising.class;
      case USER -> AIUser.class;
      case INVESTOR -> Investor.class;
      case TAG -> Tag.class;
    };
  }

  private ComplianceEntityField generateEntityField(Field field, Class calculationClass,
      ComplianceEntity complianceEntity) {

    ComplianceEntityField complianceEntityField = new ComplianceEntityField();
    TypeIs typeIs = field.getDeclaredAnnotation(TypeIs.class);
    FollowsRule followsRule = field.getDeclaredAnnotation(FollowsRule.class);
    EnumField enumField = field.getDeclaredAnnotation(EnumField.class);
    RuleField ruleField = field.getDeclaredAnnotation(RuleField.class);
    List<String> compatibleOperators = ruleField != null
        ? List.of(ruleField.operators())
        : new ArrayList<>();
    boolean collection = Collection.class.isAssignableFrom(field.getType());
    Class fieldClass = null;
    if (collection) {
      fieldClass = (Class<?>) ((ParameterizedType) field.getGenericType()).getActualTypeArguments()[0];
    } else {
      fieldClass = field.getType();
    }
    setEntityNameData(ruleField, complianceEntityField, fieldClass);
    if (calculationClass == null) {
      String name =
          ruleField.name().equals("") ? camelOrPascalCaseToPresentationString(field.getName())
              : ruleField.name();
      complianceEntityField.setFieldName(name);
      complianceEntityField.setShowField(ruleField.show());
      List<String> entityTypes = ruleField.entityTypes().length == 0 ? Collections.singletonList(
          fieldClass.getCanonicalName())
          : Arrays.stream(ruleField.entityTypes()).map(aClass -> aClass.getCanonicalName())
              .collect(Collectors.toList());
      complianceEntityField.setEntityFieldTypes(entityTypes);
      complianceEntityField.getParameterTypes()
          .addAll(Arrays.stream(ruleField.parameterTypes()).toList());
      complianceEntityField.setAlertRoleField(ruleField.alertRoleField());

    } else {
      complianceEntityField.setFieldName(field.getName());
      complianceEntityField.setShowField(ruleField == null || ruleField.show());
      complianceEntityField.setAlertRoleField(false);
    }
    complianceEntityField.setFieldTypeClass(fieldClass);
    complianceEntityField.setSearchTerm(field.getName());
    complianceEntityField.setFieldOfEntityType(
        fieldClass.getDeclaredAnnotation(Entity.class) != null);
    complianceEntityField.setCollection(collection);
    complianceEntityField.setCalculationClass(calculationClass);
    complianceEntityField.setFieldOwner(complianceEntity);
    complianceEntityField.setFieldTypeExtendsAfricinvest(
        AfricinvestEntity.class.isAssignableFrom(fieldClass));
    if (compatibleOperators.isEmpty()) {
      complianceEntityField.getFieldOperators().addAll(
          operators.stream().filter(operator -> compatibleOperator(operator, complianceEntityField))
              .toList());
    } else {
      complianceEntityField.getFieldOperators().addAll(
          operators.stream()
              .filter(operator -> compatibleOperators.contains(operator.getMethodName()))
              .toList());
    }
    if (typeIs != null) {
      addTypeIsOperator(complianceEntityField, typeIs);
    } else if (enumField != null) {
      addEnumFieldLogic(enumField, fieldClass, complianceEntityField);
    } else if (followsRule != null && complianceEntityField.getFieldOfEntityType()
        && complianceEntityRepository.findByClassPath(
        complianceEntityField.getFieldType()) != null) {
      complianceEntityField.getFieldOperators().add(followsRuleOperator);
    }
    if (complianceEntityField.getSearchTerm().equalsIgnoreCase("id")) {
      complianceEntityField.setShowField(false);
    }
    if (ruleField != null) {
      initFieldFilters(fieldClass, ruleField, complianceEntityField);
    }
    return complianceEntityField;
  }

  public void setEntityNameData(RuleField ruleField, ComplianceEntityField complianceEntityField, Class fieldClass) {
    String entityName = ruleField == null ? "name" : ruleField.entityName();
    complianceEntityField.setEntityName(entityName);
    complianceEntityField.setNamedEntityWithString(Arrays
        .stream(fieldClass.getDeclaredFields())
        .anyMatch(subField -> subField.getName().equals(entityName)
            && subField.getType().getName().equals(String.class.getName())
        )
    );
    if (specialNamedClasses.contains(fieldClass)) {
      complianceEntityField.setNamedEntityWithString(true);
    }
    complianceEntityField.setNamedEntityWithAfricinvest(
        Arrays.stream(fieldClass.getDeclaredFields())
            .anyMatch(subField -> subField.getName().equals(entityName)
                && AfricinvestEntity.class.isAssignableFrom(subField.getType())));
  }

  public void addEnumFieldLogic(EnumField enumField, Class fieldClass, ComplianceEntityField complianceEntityField) {
    List<String> enumValues = null;
    List<String> presentationValues = null;
    if (enumField.useDefault()) {
      enumValues = getEnumValues(fieldClass);
      presentationValues = enumValues.stream().map(this::enumStringToPresentationString).toList();
    } else {
      enumValues = Arrays.stream(enumField.EnumStringValues()).toList();
      presentationValues = Arrays.stream(enumField.values()).toList();
    }
    for (int i = 0; i < enumValues.size(); i++) {
      complianceEntityField.getEnumValuesMapping()
          .put(presentationValues.get(i), enumValues.get(i));
    }
  }

  public void addTypeIsOperator(ComplianceEntityField complianceEntityField, TypeIs typeIs) {
    complianceEntityField.getFieldOperators().add(typeIsOperator);
    HashMap<String, String> typeIsMapping = new HashMap<>();
    List<String> classes = Arrays.stream(typeIs.classes()).map(Class::getCanonicalName)
        .collect(Collectors.toList());
    String[] values = typeIs.values();
    for (int i = 0; i < classes.size(); i++) {
      String value = values.length - 1 < i ? typeIs.classes()[i].getSimpleName() : values[i];
      typeIsMapping.put(value, classes.get(i));
    }
    complianceEntityField.setTypeIsMapping(typeIsMapping);
  }

  public List<String> getEnumValues(Class enumClass) {
    return Arrays.stream(enumClass.getEnumConstants()).map(Object::toString).toList();
  }

  public String enumStringToPresentationString(String enumString) {
    String presentationString = WordUtils.capitalizeFully(enumString.replace("_", " "));
//    System.out.println("enum string : " + enumString);
//    System.out.println("presentation string : " + presentationString);
    return presentationString;
  }

  private List<ComplianceEntityField> generateVirtualField(Field field,
      ComplianceEntity complianceEntity) {
    VirtualField virtualField = field.getDeclaredAnnotation(VirtualField.class);

    String virtualFieldName = virtualField.name().equals("")
        ? camelOrPascalCaseToPresentationString(field.getName())
        : virtualField.name();

    List<String> fieldNames = List.of(virtualField.virtualFields());
    List<Field> subFields = Arrays
        .stream(field.getType().getDeclaredFields())
        .filter(subField -> subField.getDeclaredAnnotation(RuleField.class) != null)
        .toList();
    if (!fieldNames.isEmpty()) {
      subFields = subFields
          .stream()
          .filter(subField -> fieldNames.contains(subField.getName()))
          .toList();
    }

    List<ComplianceEntityField> result = subFields
        .stream()
        .map(subField -> generateEntityField(subField, null, complianceEntity))
        .toList();
    result.forEach(subField -> {
      subField.setFieldName(virtualFieldName + subField.getFieldName());
      subField.setSearchTerm(field.getName() + "." + subField.getSearchTerm());
    });
    return result;
  }

  private ComplianceEntity getComplianceEntityByClassPath(String classPath) {
    return this.complianceEntities
        .stream()
        .filter(complianceEntity -> complianceEntity.getClassPath().equals(classPath))
        .findFirst()
        .orElse(null);
  }

  private ComplianceEntity getComplianceEntityById(Long id) {
    return this.complianceEntities
        .stream()
        .filter(complianceEntity -> complianceEntity.getId().equals(id))
        .findFirst()
        .orElse(null);
  }

  private ComplianceEntityField updateComplianceEntityField(
      ComplianceEntityField complianceEntityField, ComplianceEntity complianceEntity) {
    ComplianceEntity entity = getComplianceEntityById(complianceEntity.getId());
    if (entity == null) {
      return complianceEntityField;
    }
    entity.getComplianceEntityFields().stream()
        .filter(field -> !(field instanceof ComplianceEntityCustomField))
        .filter(field -> field.getSearchTerm().equals(complianceEntityField.getSearchTerm()))
        .findFirst()
        .ifPresent(originalField -> complianceEntityField.setId(originalField.getId()));
    return complianceEntityField;
  }

  private void updateComplianceEntityCustomField(
      ComplianceEntityCustomField complianceEntityCustomField,
      ComplianceEntity complianceEntity) {
    ComplianceEntity entity = getComplianceEntityById(complianceEntity.getId());
    if (entity == null) {
      return;
    }

    entity
        .getComplianceEntityFields()
        .stream()
        .filter(field -> field instanceof ComplianceEntityCustomField)
        .filter(field -> ((ComplianceEntityCustomField) field)
            .getCustomField()
            .getId()
            .equals(complianceEntityCustomField.getCustomField().getId()))
        .findFirst()
        .ifPresent(originalField -> complianceEntityCustomField.setId(originalField.getId()));
  }

  private ComplianceEntity updateComplianceEntity(ComplianceEntity complianceEntity) {
    ComplianceEntity originalEntity = getComplianceEntityByClassPath(
        complianceEntity.getClassPath());
    if (originalEntity != null) {
      complianceEntity.setId(originalEntity.getId());
    }
    return complianceEntity;
  }


  private ComplianceOperator generateTypeIsOperator() {
    ComplianceOperator typeIsOperator = new ComplianceOperator();
    typeIsOperator.setParameterTypeClass(Object.class);
    typeIsOperator.setName("Type is");
    typeIsOperator.setMethodName("typeIs");
    typeIsOperator.setMultiple(false);
    typeIsOperator.setRootMethod(false);
    typeIsOperator.setNegateMethod(false);
    typeIsOperator.setArgumentCount(1);
    return typeIsOperator;
  }

  private ComplianceOperator generateInOperator(boolean negate) {
    ComplianceOperator inOperator = new ComplianceOperator();
    inOperator.setParameterTypeClass(Object.class);
    inOperator.setName(negate ? "not in" : "in");
    inOperator.setMethodName("in");
    inOperator.setMultiple(true);
    inOperator.setRootMethod(true);
    inOperator.setNegateMethod(negate);
    inOperator.setArgumentCount(1);
    return inOperator;
  }

  private ComplianceOperator generateBetweenOperator(boolean negate) {
    ComplianceOperator betweenOperator = new ComplianceOperator();
    betweenOperator.setParameterTypeClass(Comparable.class);
    betweenOperator.setName(negate ? "not between" : "between");
    betweenOperator.setMethodName("between");
    betweenOperator.setMultiple(false);
    betweenOperator.setRootMethod(false);
    betweenOperator.setNegateMethod(negate);
    betweenOperator.setArgumentCount(ARGUMENT_COUNT);
    return betweenOperator;
  }

  private ComplianceOperator generateFollowsRuleOperator() {
    ComplianceOperator followsRuleOperator = new ComplianceOperator();
    followsRuleOperator.setParameterTypeClass(Object.class);
    followsRuleOperator.setName("followsRule");
    followsRuleOperator.setMethodName("followsRule");
    followsRuleOperator.setMultiple(false);
    followsRuleOperator.setRootMethod(false);
    followsRuleOperator.setNegateMethod(false);
    followsRuleOperator.setArgumentCount(0);
    return followsRuleOperator;
  }


  private void updateOperator(
      ComplianceOperator operator,
      List<ComplianceOperator> originalOperators
  ) {
    originalOperators
        .stream()
        .filter(complianceOperator ->
            complianceOperator.getMethodName().equals(operator.getMethodName()) &&
                complianceOperator.getNegateMethod().equals(operator.getNegateMethod())
        )
        .findFirst()
        .ifPresent(originalOperator -> operator.setId(originalOperator.getId()));
  }

  private boolean compatibleOperator(ComplianceOperator complianceOperator,
      ComplianceEntityField field) {
    if (specialOperators.contains(complianceOperator.getMethodName())) {
      return false;
    }
    Class fieldClass = field.getFieldTypeClass();
    boolean compatible = complianceOperator.getParameterTypeClass().isAssignableFrom(fieldClass);
    if (complianceOperator.getMethodName().equals("in")) {
      compatible = compatible && (field.getFieldTypeExtendsAfricinvest()
          || field.getNamedEntityWithAfricinvest() || field.getNamedEntityWithString()
          || field.isEnumField());
    } else if (Arrays.asList("greaterThan", "greaterThanOrEqualTo", "lessThan", "lessThanOrEqualTo",
            "between")
        .contains(complianceOperator.getMethodName())) {
      compatible = compatible && (Number.class.isAssignableFrom(fieldClass) || field.getFieldType()
          .endsWith(".Date"));
    }
    return compatible;
  }

  private String camelOrPascalCaseToPresentationString(String string) {
    String[] stringList = string.split(RegexConstants.DOT_SPLIT);
    String camelCaseString = stringList[stringList.length - 1];
    camelCaseString = camelCaseString.substring(0, 1).toLowerCase() + camelCaseString.substring(1);
    String presentationString = camelCaseString.codePoints().mapToObj(
            c -> Character.isUpperCase(c) ? " " + (char) c : "" + (char) c)
        .collect(Collectors.joining());
    return presentationString.substring(0, 1).toUpperCase() + presentationString.substring(1);
  }
}
