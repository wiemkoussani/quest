package com.africinvest.erp.agentic.model.portfolio;

import com.africinvest.erp.dto.deal.InvestmentEntityDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DealPortfolioSummaryDto {

  private Double totalDealSize;

  private InvestmentEntityDto secondInvestment;

  private List<InvestmentEntityDto> coInvestments;

  private String companyStatus;

  private String dealStatus;

  private List<FundNameDto> funds;

  private OfficeDto office;

  private boolean inPortfolio;
}
