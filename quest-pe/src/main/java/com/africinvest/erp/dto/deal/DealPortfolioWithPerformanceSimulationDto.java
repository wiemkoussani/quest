package com.africinvest.erp.dto.deal;

import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.enumerations.DealTypeEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealPortfolioWithPerformanceSimulationDto {

  private String companyName;

  private List<GICSDto> sectors;

  private CurrencyDto localCurrency;

  private CurrencyDto foreignCurrency;

  private ParameterDto hotDeal;

  private LocationDto country;

  private String dealStatus;

  private String dealStatusColor;

  private Long id;

  private DealTypeEnum investmentType;

  private Long identifiedDate;

  private DealInvestmentsDto investmentEntities;

  private OfficeDto office;

  private PortfolioPerformanceSimulation portfolioSimulation;

  private List<InvestmentEntityDto> relatedInvestments;

  private String sourceName;

  private ParameterDto sourceType;

  private String soughtTransaction;

  private String businessDescription;

  private DealPortfolioInformationDto portfolioInformation;

  private String companyDescription;

  private List<GICSDto> companySectors;

  public DealPortfolioWithPerformanceSimulationDto() {
    this.investmentEntities = new DealInvestmentsDto();
    this.relatedInvestments = new ArrayList<>();
    this.sectors = new ArrayList<>();
    this.portfolioSimulation = new PortfolioPerformanceSimulation();
    this.companySectors = new ArrayList<>();
  }

}
