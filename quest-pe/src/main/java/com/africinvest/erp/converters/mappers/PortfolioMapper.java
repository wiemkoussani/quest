package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.portfolio.PortfolioLoanSlimDto;
import com.africinvest.erp.agentic.model.portfolio.PortfolioPositionSlimDto;
import com.africinvest.erp.agentic.model.portfolio.PortfolioTransactionSlimDto;
import com.africinvest.erp.agentic.model.portfolio.PortfolioPerformanceMetricsDto;
import com.africinvest.erp.agentic.model.portfolio.DealPortfolioSummaryDto;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.dto.deal.RelatedDealsDto;
import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import com.africinvest.erp.domain.position.Position;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.service.impl.portfolio.PortfolioServiceImpl;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.PortfolioHistory;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulationHistory;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.deal.InvestmentDivestmentIndicatorDto;
import com.africinvest.erp.dto.deal.PortfolioHistoryDto;
import com.africinvest.erp.dto.deal.PortfolioPerformanceSimulationHistoryDto;
import com.africinvest.erp.enumerations.InvestmentScopeEnum;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;



import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, DealOverviewMapper.class, ParameterMapper.class, PortfolioServiceImpl.class})
public interface PortfolioMapper {
  @Mapping(target = "costOfExitedEquity", ignore = true)
  PortfolioPerformanceSimulationHistory portfolioPerformanceSimulationHistoryDtoToPortfolioPerformanceSimulationHistory(
      PortfolioPerformanceSimulationHistoryDto portfolioPerformanceSimulationHistoryDto);

  @Mapping(target = "costOfExitedEquity", ignore = true)
  PortfolioPerformanceSimulationHistoryDto portfolioPerformanceSimulationHistoryToPortfolioPerformanceSimulationHistoryDto(
      PortfolioPerformanceSimulationHistory portfolioPerformanceSimulationHistory);

  @Mapping(target = "costOfExitedEquity", ignore = true)
  @Mapping(target = "firstInvestmentDate", source = "firstInvestmentDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "lastDivestmentValoDate", source = "lastDivestmentValoDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "lastDivestmentDate", source = "lastDivestmentDate", qualifiedByName = "convertDateToTimestamp")
  PortfolioPerformanceSimulation portfolioPerformanceSimulationHistoryToPortfolioPerformanceSimulation(
      PortfolioPerformanceSimulationHistory portfolioPerformanceSimulationHistory);


  @Mapping(target = "deal", ignore = true)
  @Mapping(target = "simulationsHistory", ignore = true)
  PortfolioHistory portfolioHistoryDtoToPortfolioHistory(PortfolioHistoryDto portfolioHistoryDto);

  @Mapping(target = "simulationsHistory", source = "simulationsHistory", qualifiedByName = "setPortfolioHistoryDtoSimulationsHistory")
  PortfolioHistoryDto portfolioHistoryToPortfolioHistoryDto(PortfolioHistory portfolioHistory);

  @Named("setPortfolioHistoryDtoSimulationsHistory")
  default List<PortfolioPerformanceSimulationHistoryDto> setPortfolioHistoryDtoSimulationsHistory(List<PortfolioPerformanceSimulationHistory> portfolioPerformanceSimulationHistoryList) {
    return portfolioPerformanceSimulationHistoryList.stream()
        .sorted(Comparator.comparing(PortfolioPerformanceSimulationHistory::getCalculationDate))
        .map(this::portfolioPerformanceSimulationHistoryToPortfolioPerformanceSimulationHistoryDto).collect(Collectors.toList());
  }
  @Mapping(target = "dealId", source = "id")
  @Mapping(target = "investDate", source = "portfolioSimulation.firstInvestmentDate")
  @Mapping(target = "valDate", source = "portfolioSimulation.lastDivestmentValoDate")
  @Mapping(target = "exitDate", source = "portfolioSimulation.lastDivestmentDate")
  @Mapping(target = "investedInEquity", source = "portfolioSimulation.investedInEquity")
  @Mapping(target = "investedInEquityCatalog", source = "portfolioSimulation.investedInEquityCatalog")
  @Mapping(target = "investedInEquityHorsCatalog", source = "portfolioSimulation.investedInEquityHorsCatalog")
  @Mapping(target = "investedInEquityFree", source = "portfolioSimulation.investedInEquityFree")
  @Mapping(target = "investedInDebt", source = "portfolioSimulation.investedInDebt")
  @Mapping(target = "investedInDebtCatalog", source = "portfolioSimulation.investedInDebtCatalog")
  @Mapping(target = "investedInDebtHorsCatalog", source = "portfolioSimulation.investedInDebtHorsCatalog")
  @Mapping(target = "investedInDebtFree", source = "portfolioSimulation.investedInDebtFree")
  @Mapping(target = "totalInvested", source = "portfolioSimulation.totalInvested")
  @Mapping(target = "divested", source = "portfolioSimulation.divested")
  @Mapping(target = "divestedPartEquity", source = "portfolioSimulation.divestedPartEquity")
  @Mapping(target = "divestedPartDebt", source = "portfolioSimulation.divestedPartDebt")
  @Mapping(target = "realizedProceeds", source = "portfolioSimulation.realizedProceeds")
  @Mapping(target = "grossIrr", source = "portfolioSimulation.grossIrr")
  @Mapping(target = "percentHolding", ignore = true)
  @Mapping(target = "percentRealized", ignore = true)
  InvestmentDivestmentIndicatorDto dealToInvestmentDivestmentIndicatorDto(
          DealPortfolioWithPerformanceSimulationDto deal);
  @Mapping(target = "costOfExitedEquity", ignore = true)
  @Mapping(target = "firstInvestmentDate", source = "firstInvestmentDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "lastDivestmentValoDate", source = "lastDivestmentValoDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(target = "lastDivestmentDate", source = "lastDivestmentDate", qualifiedByName = "convertTimestampToDate")
  PortfolioPerformanceSimulationHistoryDto portfolioPerformanceSimulationToPortfolioPerformanceSimulationHistoryDto(
      PortfolioPerformanceSimulation portfolioPerformanceSimulation);

  List<InvestmentDivestmentIndicatorDto> mapDealsToInvestmentIndicators(
      List<DealPortfolioWithPerformanceSimulationDto> deals);

  // ---- Portfolio section tool mappings ----

  @Mapping(target = "company", source = "company", qualifiedByName = "companyToNameTrimmed")
  @Mapping(target = "fund", source = "fund", qualifiedByName = "fundToNameTrimmed")
  @Mapping(target = "subFund", source = "subFund", qualifiedByName = "subFundToName")
  @Mapping(target = "committee", source = "committeeMeeting", qualifiedByName = "committeeToName")
  @Mapping(target = "sector", source = "company", qualifiedByName = "companyToSector")
  @Mapping(target = "instrument", source = "instrument.name")
  @Mapping(target = "investmentScope", source = "investmentScope", qualifiedByName = "investmentScopeToString")
  @Mapping(target = "amountInFcy", source = "amountInFcy")
  @Mapping(target = "currency", source = "currency.name")
  @Mapping(target = "transactionType", source = "transactionNature", qualifiedByName = "cashflowToTransactionType")
  @Mapping(target = "status", source = "transactionNature.description")
  @Mapping(target = "date", source = "date")
  @Mapping(target = "transactionNature", source = "transactionNature", qualifiedByName = "cashflowToTransactionType")
  @Mapping(target = "description", source = "description")
  PortfolioTransactionSlimDto fundCashflowToPortfolioTransactionSlimDto(FundCashflow cashflow);

  List<PortfolioTransactionSlimDto> fundCashflowsToPortfolioTransactionSlimDtos(List<FundCashflow> cashflows);

  @Mapping(target = "loanName", source = "name")
  @Mapping(target = "evaluate", ignore = true)
  @Mapping(target = "type", source = "type", qualifiedByName = "loanTypeToString")
  @Mapping(target = "interests", source = "totalInterests")
  @Mapping(target = "ratePercentage", source = "ratePercentage")
  PortfolioLoanSlimDto loanToPortfolioLoanSlimDto(Loan loan);

  List<PortfolioLoanSlimDto> loansToPortfolioLoanSlimDtos(List<Loan> loans);

  @Named("subFundToName")
  default String subFundToName(SubFund subFund) {
    return subFund != null && subFund.getFund() != null ? subFund.getFund().getName() : null;
  }

  @Named("committeeToName")
  default String committeeToName(CommitteeMeeting meeting) {
    return meeting != null && meeting.getCommitteeMemberType() != null ? meeting.getCommitteeMemberType().getValue() : null;
  }

  @Named("companyToSector")
  default String companyToSector(Company company) {
    if (company == null) {
      return null;
    }
    // Use companyGroupIndustry and get first item's GICSDto.name
    if (company.getCompanyGroupIndustry() != null && !company.getCompanyGroupIndustry().isEmpty()
        && company.getCompanyGroupIndustry().get(0) != null) {
      String name = company.getCompanyGroupIndustry().get(0).toGICSDto().getName();
      return name != null ? name.trim() : null;
    }
    return null;
  }

  @Named("companyToNameTrimmed")
  default String companyToNameTrimmed(Company company) {
    return company != null && company.getName() != null ? company.getName().trim() : null;
  }

  @Named("fundToNameTrimmed")
  default String fundToNameTrimmed(com.africinvest.erp.domain.fund.Fund fund) {
    return fund != null && fund.getName() != null ? fund.getName().trim() : null;
  }

  @Named("investmentScopeToString")
  default String investmentScopeToString(InvestmentScopeEnum scope) {
    return scope != null ? scope.toString() : null;
  }

  @Named("cashflowToTransactionType")
  default String cashflowToTransactionType(InvestementCashflowType transactionNature) {
    return transactionNature != null && transactionNature.getType() != null ? transactionNature.getType().toString() : null;
  }

  @Named("loanTypeToString")
  default String loanTypeToString(com.africinvest.erp.enumerations.LoanType type) {
    return type != null ? type.toString() : null;
  }

  @Named("multiCurrencyAmountToDouble")
  default Double multiCurrencyAmountToDouble(MultiCurrencyAmount amount) {
    return amount != null && amount.getAmountIC() != null ? amount.getAmountIC().doubleValue() : null;
  }

  // ---- Position → PortfolioPositionSlimDto ----
  // Delegates to PortfolioServiceImpl.toPortfolioPositionSlimDto via MapStruct 'uses' mechanism.
  PortfolioPositionSlimDto positionToPortfolioPositionSlimDto(Position position);

  // ---- PortfolioPerformanceSimulation → PortfolioPerformanceMetricsDto ----
  
  @Mapping(target = "realCost", source = "costOfExited")
  @Mapping(target = "divIntRealized", source = "dividendsAndInterests")
  @Mapping(target = "exProc", source = "realizedProceeds")
  @Mapping(target = "gainLossRealized", source = "capitalGain")
  @Mapping(target = "momRealized", source = "costMultiple")
  @Mapping(target = "irrRealized", source = "grossIrr")
  @Mapping(target = "unrealCost", source = "costOfUnrealized")
  @Mapping(target = "divIntUnrealized", source = "unrealizedDividendsAndInterests")
  @Mapping(target = "fmv", source = "fmv")
  @Mapping(target = "gainLossUnrealized", source = "unrealizedCapitalGain")
  @Mapping(target = "momUnrealized", source = "unrealizedCostMultiple")
  @Mapping(target = "irrUnrealized", source = "unrealizedGrossIrr")
  @Mapping(target = "valuationMethod", source = "valuationMethod.value")
  @Mapping(target = "gainLossOverall", source = "overallCapitalGain")
  @Mapping(target = "momOverall", source = "overallCostMultiple")
  @Mapping(target = "irrOverall", source = "overallGrossIrr")
  PortfolioPerformanceMetricsDto portfolioPerformanceSimulationToPortfolioPerformanceMetricsDto(
      PortfolioPerformanceSimulation simulation);

  // ---- AffiliateModelDto → PortfolioDealAffiliateSimpleDto ----
  @Mapping(target = "name", source = "name.name")
  @Mapping(target = "boardRepresentatives", source = "boardRepresentatives", qualifiedByName = "extractBoardRepresentativeNames")
  com.africinvest.erp.agentic.model.portfolio.PortfolioDealAffiliateSimpleDto affiliateModelDtoToPortfolioDealAffiliateSimpleDto(
      com.africinvest.erp.dto.company.AffiliateModelDto affiliateModelDto);

  @Named("extractBoardRepresentativeNames")
  default List<String> extractBoardRepresentativeNames(List<com.africinvest.erp.dto.crm.AfricinvestEntityDto> boardRepresentatives) {
    return boardRepresentatives == null || boardRepresentatives.isEmpty() 
        ? new ArrayList<>()
        : boardRepresentatives.stream()
            .map(com.africinvest.erp.dto.crm.AfricinvestEntityDto::getName)
            .collect(Collectors.toList());
  }

  @Mapping(target = "totalDealSize", ignore = true)
  @Mapping(target = "secondInvestment", ignore = true)
  @Mapping(target = "coInvestments", ignore = true)
  @Mapping(target = "companyStatus", ignore = true)
  @Mapping(target = "office", ignore = true)
  @Mapping(target = "inPortfolio", source = "inPortfolioCompany")
  DealPortfolioSummaryDto relatedDealsDtoToDealPortfolioSummaryDto(RelatedDealsDto relatedDeals);

  default List<com.africinvest.erp.agentic.model.portfolio.PortfolioDealAffiliateSimpleDto> affiliateModelDtoListToPortfolioDealAffiliateSimpleDtoList(
      List<com.africinvest.erp.dto.company.AffiliateModelDto> affiliates) {
    return affiliates == null || affiliates.isEmpty()
        ? new ArrayList<>()
        : affiliates.stream()
            .map(this::affiliateModelDtoToPortfolioDealAffiliateSimpleDto)
            .collect(Collectors.toList());
  }
}

