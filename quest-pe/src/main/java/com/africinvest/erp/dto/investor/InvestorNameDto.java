package com.africinvest.erp.dto.investor;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorNameDto {

  private Long id;
  private AfricinvestEntityDto investorEntity;

  public InvestorNameDto() {
  }

  public InvestorNameDto(Long id, AfricinvestEntitySummary entity) {
    this.id = id;
    this.investorEntity = entity.toAfricinvestEntityDto();
  }

  public String getName() {
    return investorEntity != null ? investorEntity.getName() : null;
  }

}
