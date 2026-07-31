package com.africinvest.erp.enumerations;

public enum InvestorCashflowCategoryEnum {


  INVESTMENT(InvestorCashflowCategoryGroupEnum.CONTRIBUTION),
  MANAGEMENT_FEES(InvestorCashflowCategoryGroupEnum.CONTRIBUTION),
  ORG_EXP(InvestorCashflowCategoryGroupEnum.CONTRIBUTION),
  OP_EXP(InvestorCashflowCategoryGroupEnum.CONTRIBUTION),
  BROKEN_DEAL_COST(InvestorCashflowCategoryGroupEnum.CONTRIBUTION),
  VEHICLE_EXPENSES(InvestorCashflowCategoryGroupEnum.CONTRIBUTION),
  EQUIV_ADD_CONTRIBUTION(InvestorCashflowCategoryGroupEnum.EQUALISATION),
  EQUIV_ADD_PAYMENT(InvestorCashflowCategoryGroupEnum.EQUALISATION),
  EXIT_PROCEEDS(InvestorCashflowCategoryGroupEnum.DISTRIBUTION),
  EXCESS_CASH(InvestorCashflowCategoryGroupEnum.DISTRIBUTION),
  RECYCLABLE_DIVESTMENT(InvestorCashflowCategoryGroupEnum.DISTRIBUTION),
  DIVIDENDS(InvestorCashflowCategoryGroupEnum.DISTRIBUTION),
  INTEREST(InvestorCashflowCategoryGroupEnum.DISTRIBUTION);

  private InvestorCashflowCategoryGroupEnum investorCashflowCategoryGroup;

  private InvestorCashflowCategoryEnum(InvestorCashflowCategoryGroupEnum group) {
    this.investorCashflowCategoryGroup = group;
  }

  public InvestorCashflowCategoryGroupEnum getInvestorCashflowCategoryGroup() {
    return investorCashflowCategoryGroup;
  }
}
