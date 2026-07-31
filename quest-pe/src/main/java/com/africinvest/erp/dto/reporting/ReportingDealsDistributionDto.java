package com.africinvest.erp.dto.reporting;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.enumerations.DealTypeEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportingDealsDistributionDto {

  private String name;

  private Integer nbOfCoInvestmentDeals;

  private Integer nbOfCrossInvestmentDeals;

  private Integer nbOfInitialInvestmentDeals;

  private List<ReportingDealsDistributionDto> nodes;

  public ReportingDealsDistributionDto() {
    this.nodes = new ArrayList<ReportingDealsDistributionDto>();
  }

  public ReportingDealsDistributionDto(String name, Deal deal) {
    this();
    this.name = name;
    this.nbOfCoInvestmentDeals =
        deal.getInvestmentTypeParameter().getInvestmentType().equals(DealTypeEnum.COINV) ? 1 : 0;
    this.nbOfCrossInvestmentDeals =
        deal.getInvestmentTypeParameter().getInvestmentType().equals(DealTypeEnum.CROSSINV) ? 1 : 0;
    this.nbOfInitialInvestmentDeals =
        deal.getInvestmentTypeParameter().getInvestmentType().equals(DealTypeEnum.INITIALINV) ? 1 : 0;
  }

  public ReportingDealsDistributionDto(String name, ReportingDealsDistributionDto dealStat) {
    this();
    this.name = name;
    this.nbOfCoInvestmentDeals = dealStat.getNbOfCoInvestmentDeals();
    this.nbOfCrossInvestmentDeals = dealStat.getNbOfCrossInvestmentDeals();
    this.nbOfInitialInvestmentDeals = dealStat.getNbOfInitialInvestmentDeals();
  }

  public void addToNbOfDealTypes(ReportingDealsDistributionDto dealDistribution) {
    this.nbOfCoInvestmentDeals += dealDistribution.getNbOfCoInvestmentDeals();
    this.nbOfCrossInvestmentDeals += dealDistribution.getNbOfCrossInvestmentDeals();
    this.nbOfInitialInvestmentDeals += dealDistribution.getNbOfInitialInvestmentDeals();
  }

  public void addToNodes(ReportingDealsDistributionDto dealDistribution) {
    this.nodes.add(dealDistribution);
  }

}
