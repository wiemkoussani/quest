package com.africinvest.erp.dto.deal;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RelatedDealsDto {

  private List<DealGridDto> deals = new ArrayList<>();

  private List<DealGridDto> followOnDeals = new ArrayList<>();

  private boolean inPortfolioCompany;

  private boolean enabledFollowOn;

}
