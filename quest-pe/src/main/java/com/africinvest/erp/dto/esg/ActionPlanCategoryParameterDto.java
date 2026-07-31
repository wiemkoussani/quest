package com.africinvest.erp.dto.esg;

import static com.africinvest.erp.enumerations.ParameterTypeEnum.ACTION_PLAN_CATEGORY;

import com.africinvest.erp.domain.esg.ActionPlanCategoryParameter;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.enumerations.ActionPlanCategoryEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActionPlanCategoryParameterDto extends ParameterDto {

  private ActionPlanCategoryEnum actionPlanCategoryEnum;

  public ActionPlanCategoryParameterDto() {
  }

  public ActionPlanCategoryParameterDto(Long id,
      ParameterTypeEnum type,
      String value,
      boolean active,
      boolean defaultValue,
      Integer sortRank,
      ActionPlanCategoryEnum actionPlanCategoryEnum) {
    super(id, type, value, active, sortRank, defaultValue);
    this.actionPlanCategoryEnum = actionPlanCategoryEnum;
  }

  @Deprecated
  public ActionPlanCategoryParameter toActionPlanCategory() {
    ActionPlanCategoryParameter result = new ActionPlanCategoryParameter();
    result.setId(getId());
    result.setType(ACTION_PLAN_CATEGORY);
    result.setActive(isActive());
    result.setValue(getValue());
    result.setSortRank(getSortRank());
    result.setActionPlanCategoryEnum(actionPlanCategoryEnum);
    return result;
  }
}
