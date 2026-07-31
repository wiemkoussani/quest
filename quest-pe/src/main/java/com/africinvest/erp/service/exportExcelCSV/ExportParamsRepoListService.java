package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface ExportParamsRepoListService {

  List<String> getAfricinvestEntitySummaryNames(AfricinvestEntityEnumType africinvestEntityEnumType);

  List<String> getCompaniesShortNamesByCategoryOther();

  List<String> getCompaniesShortNames();

  List<String> getCompaniesShortNamesByCategoryNotInvestor();

  List<String> getCompaniesShortNamesByCategoryInvestor();

  List<String> getDealCompaniesShortNames();

  List<String> getContactNames();

  List<String> getUserNames();

  List<String> getInvestorShortNames();

  List<String> getFundShortNames();

  List<String> getFundShortNamesRelatedToCapitallCall();

  List<String> getParameterValuesByTypeAndActiveTrue(ParameterTypeEnum parameterTypeEnum);

  List<String> getAllActiveOfficeNames();

  List<String> getSpvNames();

  List<String> getCountryNames();

  List<String> getCurrencyNames();

  List<String> getSectorNames();

  List<Deal> getDealsRelatedToCashflowOrValuation(boolean isCashFlowRelated);

  Map<String, List<String>> generateFundCompaniesRelatedToCashflowOrValuation( List<Deal> deals);

  Map<String, List<String>> generateDealCommittieesRelatedToCashflowOrValuation( List<Deal> deals);

  Map<String, List<FundCashflow>> generateDealCashflowsRelatedToCashflowOrValuation(List<Deal> deals);

  Map<String, List<FundCashflow>> generateInstrumentCashflowsRelatedToCashflowOrValuation(List<Deal> deals);

  Map<String, List<String>> generateCompanyInstrumentsRelatedToCashflowOrValuation(List<Deal> deals);

  Map<String, List<String>> generateFundSubFundsRelatedToCashflowOrValuation( List<Deal> deals);

  Map<String, List<String>> generateFundCompaniesRelatedToPortfolioLoan();

  Map<String, List<String>> generateFundInvestorsRelatedToInvestorLoan();

  Map<String, List<String>> generateCompanyLoans(
      Collection<List<String>> companiesShortNamesList);
}
