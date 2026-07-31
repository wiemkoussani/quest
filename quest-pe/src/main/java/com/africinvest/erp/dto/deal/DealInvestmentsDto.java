package com.africinvest.erp.dto.deal;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DealInvestmentsDto {

  private InvestmentEntityDto firstInvestment;

  private InvestmentEntityDto secondInvestment;

  private List<InvestmentEntityDto> coInvestments;

  public DealInvestmentsDto(InvestmentEntityDto firstInvestmentEntity, InvestmentEntityDto secondInvestmentEntity) {
    this.firstInvestment = firstInvestmentEntity;
    this.secondInvestment = secondInvestmentEntity;
  }
}
