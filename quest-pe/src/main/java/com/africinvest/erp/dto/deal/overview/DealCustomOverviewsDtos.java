package com.africinvest.erp.dto.deal.overview;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealCustomOverviewsDtos {

  List<Long> customKeyFiguresIds;
  List<Long> customValuationAtEntryIds;
  List<Long> customDealInfoIds;
  List<Long> customDealOverviewsIds;

  public DealCustomOverviewsDtos() {
    customKeyFiguresIds = new ArrayList<>();
    customValuationAtEntryIds = new ArrayList<>();
    customDealInfoIds = new ArrayList<>();
    customDealOverviewsIds = new ArrayList<>();
  }
}
