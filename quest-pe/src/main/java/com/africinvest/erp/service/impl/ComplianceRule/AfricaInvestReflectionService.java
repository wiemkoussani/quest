package com.africinvest.erp.service.impl.ComplianceRule;

import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.complianceRule.ComplianceEntityField;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.utils.annotations.AfricinvestEnumValue;
import com.africinvest.utils.constants.RegexConstants;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AfricaInvestReflectionService {


  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  private static AfricinvestEntityEnumType classPathToEnumGeneric(String classname) {
    classname = classname.substring(0, 1).toLowerCase() + classname.substring(1);
    System.out.println("className: " + classname);
    String enumType = classname.codePoints().mapToObj(
            c -> Character.isUpperCase(c) ? "_" + String.valueOf((char) c)
                : String.valueOf((char) c).toUpperCase())
        .collect(joining());
    List<String> enumValues = Arrays.stream(AfricinvestEntityEnumType.values())
        .map(entityEnumType -> entityEnumType.toString()).collect(toList());
    Arrays.stream(AfricinvestEntityEnumType.values())
        .anyMatch(entityEnumType -> entityEnumType.toString().equals(enumType));
    try {
      return AfricinvestEntityEnumType.valueOf(enumType);
    } catch (IllegalArgumentException e) {
      throw new RuntimeException("add AfricinvestEnumValue annotation to class (%s)".formatted(
          classname));
    }

  }


  public static AfricinvestEntityEnumType classPathToEnum(String classPath) {
    String[] stringList = classPath.split(RegexConstants.DOT_SPLIT);
    String classname = stringList[stringList.length - 1];
    try {
      Class clazz = Class.forName(classPath);
      AfricinvestEnumValue africinvestEnumValue = (AfricinvestEnumValue) clazz.getDeclaredAnnotation(
          AfricinvestEnumValue.class);
      if (africinvestEnumValue != null) {
        return africinvestEnumValue.value();
      }
    } catch (ClassNotFoundException e) {
      throw new RuntimeException(e);
    }

    return classPathToEnumGeneric(classname);
  }


  private static AfricinvestEntityEnumType getClassEnumTypeFromAnnotation(Class clazz) {
    AfricinvestEnumValue africinvestEnumValue = (AfricinvestEnumValue) clazz.getDeclaredAnnotation(
        AfricinvestEnumValue.class);
    if (africinvestEnumValue != null) {
      return africinvestEnumValue.value();
    }
    return null;
  }

  public static Class enumToClass(AfricinvestEntityEnumType entityEnumType) {
    String className = enumToClassName(entityEnumType);
    Class entityClass = ComplianceRuleInitializationService.entityClasses.stream()
        .filter(clazz -> entityEnumType.equals(getClassEnumTypeFromAnnotation(clazz))).findFirst()
        .orElse(null);
    if (entityClass != null) {
      return entityClass;
    }
    entityClass = ComplianceRuleInitializationService.entityClasses.stream()
        .filter(clazz -> clazz.getSimpleName().equals(className)).findFirst().orElse(null);
    if (entityClass == null) {
      throw new RuntimeException(
          "add AfricinvestEnumValue annotation (%s) to the corresponding class".formatted(
              entityEnumType.toString()));
    }
    return entityClass;
  }

  private static String enumToClassName(AfricinvestEntityEnumType entityEnumType) {
    if (entityEnumType == null) {
      return null;
    }
    AtomicBoolean uppercase = new AtomicBoolean(true);
    return entityEnumType.toString().codePoints().mapToObj(
        c -> {
          if (Character.valueOf((char) c).equals('_')) {
            uppercase.set(true);
            return "";
          } else if (uppercase.get() == true) {
            uppercase.set(false);
            return "" + (char) Character.toUpperCase(c);
          } else {
            return "" + (char) Character.toLowerCase(c);
          }
        }
    ).collect(joining());
  }

  public static <T> List<T> getAttribute(Object entity, String attributePath) {
    List<Object> result = List.of(entity);
    List<String> attributes = transformAttributePath(attributePath);
    for (String attribute : attributes) {
      result = result.stream().map(o -> getAttributeSimple(o, attribute)) .filter(Objects::nonNull)
          .collect(toList());
      if (result.size()>0 && Collection.class.isAssignableFrom(result.get(0).getClass())) {
        result = (List<Object>) result.stream().flatMap(o -> ((Collection) o).stream()).collect(toList());
      }
    }
    return (List<T>) result;
  }

  public static <T> List<T> getAttribute(Object entity,
      Collection<ComplianceEntityField> fieldList) {
    return fieldList.stream()
        .map(field -> AfricaInvestReflectionService.<T>getAttribute(entity, field.getSearchTerm()))
        .flatMap(List::stream).collect(
            toList());
  }


  private static Object getAttributeSimple(Object entity, String attributeName) {
    try {
      String getMethodName =
          "get" + attributeName.substring(0, 1).toUpperCase() + attributeName.substring(1);
      Method getMethod = entity.getClass().getMethod(getMethodName);
      Object result = getMethod.invoke(entity);
      return result;
    } catch (NoSuchMethodException e) {
      throw new RuntimeException(e);
    } catch (InvocationTargetException e) {
      throw new RuntimeException(e);
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }

  private static List<String> transformAttributePath(String attributePath) {
    return Arrays.stream(attributePath.split(RegexConstants.DOT_SPLIT)).collect(toList());

  }

  public AfricinvestEntityDto toAfricainvestEntityDtoBasic(Object o, String entityName) {
    AfricinvestEntityDto africinvestEntityDto = new AfricinvestEntityDto();
    try {
      String getMethodName =
          "get" + entityName.substring(0, 1).toUpperCase() + entityName.substring(1);
      Method getNameMethod = o.getClass().getMethod(getMethodName);
      Method getIdMethod = o.getClass().getMethod("getId");
      africinvestEntityDto.setId((Long) getIdMethod.invoke(o));
      Object name = getNameMethod.invoke(o);
      if (name.getClass().getName().equals(String.class.getName())) {
        africinvestEntityDto.setName((String) name);
      } else if (AfricinvestEntity.class.isAssignableFrom(name.getClass())) {
        Method getIdMethod2 = name.getClass().getMethod("getId");
        Long id = (Long) getIdMethod2.invoke(name);
        String stringName = africinvestEntitySummaryRepository.findById(id).get().getName();
        africinvestEntityDto.setName(stringName);
      } else {
        Method getNameMethod2 = name.getClass().getMethod("getName");
        africinvestEntityDto.setName((String) getNameMethod2.invoke(name));
      }

    } catch (NoSuchMethodException e) {
      throw new RuntimeException(e);
    } catch (InvocationTargetException e) {
      throw new RuntimeException(e);
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
    return africinvestEntityDto;
  }

}
