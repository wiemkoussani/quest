package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.fund.FundNameDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestmentEntityDto {

  private Long id;

  private FundNameDto investmentEntity;

  private Double investmentSize;
  private Double investmentSizeLcy;
  private Double potentialFollowOnInvestment;
  private Double initialTicket;
  private Double initialTicketLcy;

  public InvestmentEntityDto() {
  }

  public InvestmentEntityDto(Double investmentSize,
      Double investmentSizeLcy, Double potentialFollowOnInvestment, Double initialTicket,
      Double initialTicketLcy) {
    this.investmentSize = investmentSize;
    this.investmentSizeLcy = investmentSizeLcy;
    this.potentialFollowOnInvestment = potentialFollowOnInvestment;
    this.initialTicket = initialTicket;
    this.initialTicketLcy = initialTicketLcy;
  }
}
