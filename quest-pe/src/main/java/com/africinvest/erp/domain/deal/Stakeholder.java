package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
@RuleEntity
public class Stakeholder {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private AfricinvestEntitySummary stakeholderInfo;

  @RuleField(parameterTypes = {ParameterTypeEnum.DEAL_STAKEHOLDER_ROLE})
  @ManyToOne
  private Parameter role;

  @ManyToOne(fetch = FetchType.LAZY)
  private Deal deal;

  @OneToOne
  private SubmittedForm submittedForm;


}
