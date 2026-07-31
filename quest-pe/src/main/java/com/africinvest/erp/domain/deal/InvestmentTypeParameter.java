package com.africinvest.erp.domain.deal;

import static com.africinvest.erp.enumerations.ParameterTypeEnum.SUPER_INVESTMENT_TYPE;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.enumerations.DealTypeEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
public class InvestmentTypeParameter extends Parameter {

  @Column
  private DealTypeEnum investmentType;


  public InvestmentTypeParameter() {
    this.setType(SUPER_INVESTMENT_TYPE);
  }

  @Deprecated
  public InvestmentTypeDto toInvestmentTypeDto() {
    InvestmentTypeDto result = new InvestmentTypeDto();
    result.setId(getId());
    result.setType(SUPER_INVESTMENT_TYPE);
    result.setActive(isActive());
    result.setValue(getValue());
    result.setSortRank(getSortRank());
    result.setInvestmentType(investmentType);
    return result;
  }

}
