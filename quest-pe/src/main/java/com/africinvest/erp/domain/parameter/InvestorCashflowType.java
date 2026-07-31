package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.enumerations.InvestorCashflowCategoryEnum;
import com.africinvest.erp.enumerations.InvestorCashflowRecallableEnum;
import com.africinvest.erp.enumerations.InvestorCashflowTypeEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Audited
@Entity
@Getter
@Setter
public class InvestorCashflowType {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Column
  private String code;

  @Column
  private String description;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Long sign;

  @Column
  private InvestorCashflowTypeEnum type;

  @Column
  private Integer sortRank;

  @Column
  private InvestorCashflowCategoryEnum category;

  @Column(columnDefinition = "boolean default false")
  private boolean recallable;

  @Column
  private InvestorCashflowRecallableEnum defaultRecallableValue;

  @Column(name = "defaultValue", columnDefinition = "boolean default false")
  private boolean defaultValue = false;
}
