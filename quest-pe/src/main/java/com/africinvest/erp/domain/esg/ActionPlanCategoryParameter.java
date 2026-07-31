package com.africinvest.erp.domain.esg;

import static com.africinvest.erp.enumerations.ParameterTypeEnum.ACTION_PLAN_CATEGORY;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.esg.ActionPlanCategoryParameterDto;
import com.africinvest.erp.enumerations.ActionPlanCategoryEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
public class ActionPlanCategoryParameter extends Parameter {

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ActionPlanCategoryEnum actionPlanCategoryEnum;

  public ActionPlanCategoryParameter() {
    this.setType(ACTION_PLAN_CATEGORY);
  }

  @Deprecated
  public ActionPlanCategoryParameterDto toActionPlanCategoryDto() {
    ActionPlanCategoryParameterDto result = new ActionPlanCategoryParameterDto();
    result.setId(getId());
    result.setType(ACTION_PLAN_CATEGORY);
    result.setActive(isActive());
    result.setValue(getValue());
    result.setSortRank(getSortRank());
    result.setActionPlanCategoryEnum(actionPlanCategoryEnum);
    return result;
  }
}
