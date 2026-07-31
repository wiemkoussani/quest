package com.africinvest.erp.domain.complianceRule;

import com.africinvest.erp.enumerations.ParameterTypeEnum;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.ClassUtils;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;

import jakarta.persistence.*;
import java.util.*;
import java.util.stream.Collectors;

@Entity
@Getter
@Setter
@Inheritance
public class ComplianceEntityField {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String fieldName;
  private String searchTerm;
  private Boolean fieldOfEntityType;
  @ElementCollection(fetch = FetchType.LAZY)
  @Cascade(value = CascadeType.ALL)
  private List<String> entityFieldTypes;
  private String fieldType;
  private Boolean collection;
  private Boolean showField;
  private String calculationClassPath;
  @ManyToOne
  private ComplianceEntity fieldOwner;
  private Boolean fieldTypeExtendsAfricinvest;
  @ElementCollection(fetch = FetchType.LAZY)
  @Cascade(value = CascadeType.REMOVE)
  private Map<String, String> enumValuesMapping;
  @ElementCollection(fetch = FetchType.LAZY)
  @Cascade(value = CascadeType.REMOVE)
  private Map<String, String> typeIsMapping;
  @ManyToMany
  private Set<ComplianceOperator> fieldOperators;
  private Boolean namedEntityWithString;
  private Boolean namedEntityWithAfricinvest;
  private String entityName;
  private boolean alertRoleField;

  @ElementCollection(fetch = FetchType.LAZY)
  @Cascade(value = CascadeType.ALL)
  @Enumerated(EnumType.STRING)
  private List<ParameterTypeEnum> parameterTypes;

  @OneToMany(fetch = FetchType.LAZY, orphanRemoval = true)
  @Cascade(value = CascadeType.ALL)
  private List<ComplianceEntityFieldFilter> filters;

  public ComplianceEntityField() {
    entityFieldTypes = new ArrayList<>();
    fieldOperators = new HashSet<>();
    enumValuesMapping = new HashMap<>();
    typeIsMapping = new HashMap<>();
    parameterTypes = new ArrayList<>();
    filters = new ArrayList<>();
    alertRoleField = false;
  }

  public List<Class> getEntityFieldTypesClasses() {
    return entityFieldTypes.stream().map(s -> {
      try {
        return Class.forName(s);
      } catch (ClassNotFoundException e) {
        throw new RuntimeException(e);
      }
    }).collect(Collectors.toList());
  }

  public void setEntityFieldTypesClasses(List<Class<?>> classes) {
    entityFieldTypes = classes.stream().map(Class::getCanonicalName).collect(Collectors.toList());
  }

  public Class getFieldTypeClass() {
    try {
      return Class.forName(fieldType);
    } catch (ClassNotFoundException e) {
      throw new RuntimeException(e);
    }
  }

  public void setFieldTypeClass(Class<?> aClass) {
    if (aClass.isPrimitive()) {
      aClass = ClassUtils.primitiveToWrapper(aClass);
    }
    fieldType = aClass.getCanonicalName();
  }

  public Class getCalculationClass() {
    try {
      return Class.forName(calculationClassPath);
    } catch (ClassNotFoundException e) {
      throw new RuntimeException(e);
    }
  }

  public void setCalculationClass(Class<?> aClass) {
    calculationClassPath = aClass == null ? null : aClass.getCanonicalName();
  }

  public Object getEnumMappingFromString(String value) {
    return Enum.valueOf(getFieldTypeClass(), enumValuesMapping.get(value));
  }

  public Boolean isEnumField() {
    return getFieldTypeClass().isEnum() || getFieldTypeClass().equals(Enum.class);
  }

  public Boolean isVirtualField() {
    return searchTerm.contains(".");
  }


}
