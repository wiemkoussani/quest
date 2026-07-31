package com.africinvest.erp.domain.complianceRule;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ComplianceOperator {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String name;
  private Boolean multiple;
  private String methodName;
  private String parameterType;
  private Boolean negateMethod;
  private Boolean rootMethod;
  private Integer argumentCount;

  public Class getParameterTypeClass() {
    try {
      return Class.forName(parameterType);
    } catch (ClassNotFoundException e) {
      throw new RuntimeException(e);
    }
  }

  public void setParameterTypeClass(Class aClass) {
    parameterType = aClass.getCanonicalName();

  }

  @Override
  public String toString() {
    String res = """
        ============Operator===============");
        Name: %s
        Parameter Count: %d
        Parameter Type: %s""".formatted(name, argumentCount, parameterType);
    return res;

  }
}
