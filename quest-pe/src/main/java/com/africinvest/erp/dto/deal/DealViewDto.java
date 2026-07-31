package com.africinvest.erp.dto.deal;

import com.africinvest.erp.views.*;
import com.africinvest.erp.views.InvestmentEntityView.FundView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealViewDto {

  private String companyShortName;

  private Long companyId;

  private String africinvestSector;

  private CurrencyView currency;

  private LocationView country;

  private boolean confidential;

  private String dealStatus;

  private String dealStatusColor;

  private ArrayList<FundView> funds;

  private OrderedParameterView hotDeal;

  private Long id;

  private InvestmentTypeParameterView investmentType;

  private Long identifiedDate;

  private DealInvestmentsView investmentEntities;

  private OfficeView office;

  private Set<GICSView> sectors;

  private ParameterView sourceType;

  private ParameterView subStatus;

  private String sourceName;

  private Double totalDealSize;

  private String companyStatus;

  private String soughtTransaction;

  private String businessDescription;

  private String companyDescription;


  public DealViewDto() {
    this.investmentEntities = new DealInvestmentsView();
    //this.relatedInvestments = new ArrayList<InvestmentEntityDto>();
    this.sectors = new HashSet<>();
    this.funds = new ArrayList<FundView>();
  }
}
