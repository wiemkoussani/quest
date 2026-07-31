package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import jakarta.persistence.*;

@Entity
@Audited
@RuleEntity(show = false)
@Getter
@Setter
@Deprecated
public class KeyFigures {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @RuleField
  @Column
  private double value;

  @ManyToOne(fetch = FetchType.LAZY)
  private Deal deal;

  @ManyToOne(fetch = FetchType.LAZY)
  @NotAudited
  private DealOpportunity dealOpportunity;

  @RuleField(entityName = "value", parameterTypes = {ParameterTypeEnum.KEY_FIGURES})
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter keyFiguresParameter;
}
