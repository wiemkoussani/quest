package com.africinvest.erp.domain.complianceRule;

import java.util.HashMap;
import java.util.Map;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Getter
@Setter
@Deprecated
public class ComplianceTypeIsOperator {

  @Id
  @GeneratedValue(generator = "increment")
  @GenericGenerator(name = "increment", strategy = "increment")
  private Long id;
  @ElementCollection(fetch = FetchType.LAZY)
  @Cascade(value = org.hibernate.annotations.CascadeType.REMOVE)
  private Map<String, String> valuesMapping;
  public ComplianceTypeIsOperator() {
    valuesMapping = new HashMap<>();
  }
}
