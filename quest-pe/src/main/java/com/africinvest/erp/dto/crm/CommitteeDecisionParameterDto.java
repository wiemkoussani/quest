package com.africinvest.erp.dto.crm;

import com.africinvest.erp.domain.company.CommitteeDecisionParameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeDecisionParameterDto extends ParameterDto {

  private boolean rejected;
  private String icon;

  public CommitteeDecisionParameterDto(boolean isRejected) {
    this.rejected = isRejected;
  }

  public CommitteeDecisionParameterDto() {

  }

  @Deprecated
  public CommitteeDecisionParameter toCommitteeDecisionParameter() {
    CommitteeDecisionParameter result = new CommitteeDecisionParameter();
    result.setId(getId());
    result.setType(ParameterTypeEnum.COMMITTEE_DECISION);
    result.setActive(isActive());
    result.setValue(getValue());
    result.setSortRank(getSortRank());
    result.setRejected(rejected);
    result.setIcon(icon);
    return result;
  }
}
