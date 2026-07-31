package com.africinvest.erp.domain.complianceRule;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Cascade;

@Entity
@Getter
@Setter
public class ComplianceEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String classPath;
  private Boolean showEntity;
  private String name;
  @ElementCollection
  @Cascade(value = org.hibernate.annotations.CascadeType.REMOVE)
  private List<String> comparisonFields;
  @OneToMany(cascade = CascadeType.REMOVE, mappedBy = "fieldOwner")
  private Set<ComplianceEntityField> complianceEntityFields;
  private String converterClassPath;
  private String converterMethodName;
  private Boolean extendsAfricinvestEntity;
  private String nameAttribute;
  private Boolean nameAttributeOfTypeString;

  public ComplianceEntity() {
    comparisonFields = new ArrayList<>();
  }

  public Class getEntityClass() {
    try {
      return Class.forName(classPath);
    } catch (ClassNotFoundException e) {
      throw new RuntimeException(e);
    }
  }

  public void setEntityClass(Class<?> aClass) {
    classPath = aClass.getCanonicalName();
  }
}
