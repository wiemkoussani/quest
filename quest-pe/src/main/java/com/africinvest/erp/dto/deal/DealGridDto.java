package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealGridDto {

  private String companyShortName;

  private String africinvestSector;

  private CurrencyDto currency;

  private LocationDto country;

  private boolean confidential;

  private String dealStatus;

  private String dealStatusColor;

  private ArrayList<FundNameDto> funds;

  private OrderedParameterDto hotDeal;

  private Long id;

  private InvestmentTypeDto investmentType;

  private Long identifiedDate;

  private DealInvestmentsDto investmentEntities;

  private OfficeDto office;

  //private List<InvestmentEntityDto> relatedInvestments;

  private Set<GICSDto> sectors;

  private ParameterDto sourceType;

  private ParameterDto subStatus;

  private String sourceName;

  private Double totalDealSize;

  private String companyStatus;

  private String soughtTransaction;

  private String businessDescription;

  private String companyDescription;


  public DealGridDto() {
    this.investmentEntities = new DealInvestmentsDto();
    //this.relatedInvestments = new ArrayList<InvestmentEntityDto>();
    this.sectors = new HashSet<>();
    this.funds = new ArrayList<FundNameDto>();
  }
}
