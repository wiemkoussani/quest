package com.africinvest.erp.domain.company;

import static com.africinvest.erp.enumerations.ParameterTypeEnum.COMMITTEE_DECISION;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.crm.CommitteeDecisionParameterDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;


@Getter
@Setter
@Entity
@Audited
public class CommitteeDecisionParameter extends Parameter {

  private boolean isRejected;
  private String icon;

  public CommitteeDecisionParameter(boolean isRejected) {
    this.isRejected = isRejected;
  }

  public CommitteeDecisionParameter() {
    this.setType(ParameterTypeEnum.COMMITTEE_DECISION);

  }

  @Deprecated
  public CommitteeDecisionParameterDto toCommitteeDecisionParameterDto() {
    CommitteeDecisionParameterDto result = new CommitteeDecisionParameterDto();
    result.setId(getId());
    result.setType(COMMITTEE_DECISION);
    result.setActive(isActive());
    result.setValue(getValue());
    result.setSortRank(getSortRank());
    result.setRejected(isRejected);
    result.setIcon(icon);
    return result;
  }
}
