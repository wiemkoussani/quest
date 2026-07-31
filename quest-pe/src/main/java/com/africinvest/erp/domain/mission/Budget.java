package com.africinvest.erp.domain.mission;

import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.utils.annotations.RuleField;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Audited
@Getter
@Setter
@Entity

public class Budget {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String label;

  @ManyToOne
  @RuleField(parameterTypes = {ParameterTypeEnum.BUDGET_CATEGORIES})
  private Parameter category;

  @Column
  private Double value;

  @Column
  private String description;

  @ManyToOne
  private Currency currency;

  public Budget() {
  }
}
