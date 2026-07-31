package com.africinvest.erp.domain.complianceRule;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Cascade;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class ComplianceEntityFieldFilter {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String field;
  private String className;
  @ElementCollection
  @Cascade(value = org.hibernate.annotations.CascadeType.ALL)
  private List<String> fieldValues;

  public ComplianceEntityFieldFilter(String field, String className, String[] fieldValues) {
    this.className = className;
    this.field = field;
    this.fieldValues = List.of(fieldValues);
  }
}
