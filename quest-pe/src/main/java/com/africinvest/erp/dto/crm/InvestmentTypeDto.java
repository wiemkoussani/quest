package com.africinvest.erp.dto.crm;

import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestmentTypeDto extends ParameterDto {

  private DealTypeEnum investmentType;

  public InvestmentTypeDto() {
  }

  public InvestmentTypeDto(Long id, ParameterTypeEnum type, String value, boolean active, boolean defaultValue,
      Integer sortRank, DealTypeEnum investmentType) {
    super(id, type, value, active, sortRank, defaultValue);
    this.investmentType = investmentType;
  }


  @Deprecated
  public InvestmentTypeParameter toInvestmentType() {
    InvestmentTypeParameter result = new InvestmentTypeParameter();
    result.setId(getId());
    result.setType(getType());
    result.setActive(isActive());
    result.setValue(getValue());
    result.setSortRank(getSortRank());
    result.setInvestmentType(investmentType);

    return result;
  }
}
