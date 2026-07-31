package com.africinvest.erp.service.impl.Fund;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.FundMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.domain.fund.*;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.*;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.exception.FundNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.ValuationHistoryRepository;
import com.africinvest.erp.repository.specification.ValuationSpecification;
import com.africinvest.erp.service.Deliverables.IAiInsightsService;
import com.africinvest.erp.service.Fund.IFundPerformanceSimulator;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import com.africinvest.utils.formatters.NumericFormatter;
import java.util.*;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundPerformanceSimulatorImpl implements IFundPerformanceSimulator {

  private static final boolean CALCULATE_GROSS_PERFORMANCE = false;

  private final DealRepository dealRepo;
  private final FundRepository fundRepository;
  private final FundMapper fundMapper;
  private final ValuationHistoryRepository valuationRepository;
  private final SessionBean sessionBean;
  private final IPortfolioPerformanceSimulator portfolioPerformanceSimulator;
  private final IWorkflowService workflowService;
  private final FundCashflowRepository fundCashflowRepository;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final IAiInsightsService aiInsightsService;

  @Transactional
  public void simulateFundPerformanceGrid(
      Date calculationDate,
      FundPerformanceUsefulCollectionsWrapper fundPerformanceUsefulCollectionsWrapper,
      Vector<FundGridDto> fundDtoList,
      Long fundId,
      int fundIndex,
      PartialCashflow investorCashflow) throws IllegalStatementException {

    Fund fund = fundRepository.findById(fundId).orElse(null);
    List<Status> allPortfolioAndExitedStatusList = workflowService.getAllPortfolioAndExitedStatus();
    List<Deal> deals = dealRepo.findPublicPortfolioByFundId(allPortfolioAndExitedStatusList,
        fund.getId(),
        null);
    simulateFundPerformanceGrid(calculationDate, fundPerformanceUsefulCollectionsWrapper, fundDtoList, fund, fundIndex, deals);
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public FundGridDto simulateFundPerformanceGrid(Date calculationDate,
      FundPerformanceUsefulCollectionsWrapper fundPerformanceUsefulCollectionsWrapper, Vector<FundGridDto> fundDtoList, Fund fund,
      int fundIndex, List<Deal> deals) throws IllegalStatementException {

    if (fund == null) {
      return null;
    }
    FundGridDto fundGrid = fundMapper.fundToFundGridDto(fund);
    double investedCapital = 0;
    double realizedValue = 0;
    double unrealizedValue = 0;
    double totalValue = 0;
    double grossMoic = 0;
    FundPerformanceSimulationDto simulation = new FundPerformanceSimulationDto();
    Date maxValuationDate = new Date(Long.MIN_VALUE);
    for (ValuationHistory valuation : fund.getValuations()) {
      if (valuation.getCalculationDate().getTime() <= calculationDate.getTime()
          && maxValuationDate.getTime() < valuation.getCalculationDate().getTime()) {
        updateFundPerformanceSimulationDto(valuation, simulation);
        updateFundGridDto(valuation, fundGrid);
        maxValuationDate = valuation.getCalculationDate();
      }
    }
    fundGrid.setFundPerformance(simulation);
    if (CALCULATE_GROSS_PERFORMANCE) {
      for (CapitalCallAndDist cap : fund.getCapitalCallsAndDistributions()) {
        // calculate Paid in + add capital call to investor CF
        if (cap.isCapitalCall() && cap.getDate().getTime() <= calculationDate.getTime()) {
          fundPerformanceUsefulCollectionsWrapper.addToInvestorCashflows(new PartialCashflow(cap.getDate(), cap.getSignedAmount()));

          // calculate distributions + add distribution to
          if (cap.isDistribution() && cap.getDate().getTime() <= calculationDate.getTime()) {
            fundPerformanceUsefulCollectionsWrapper.addToInvestorCashflows(new PartialCashflow(cap.getDate(), cap.getAmount()));
          }

          if (cap.isResidualValue() && cap.getDate().getTime() <= calculationDate.getTime()) {
            PartialCashflow investorCashflow = fundPerformanceUsefulCollectionsWrapper.getFromResidualInvestorCashflowMap(
                cap.getInvestor());
            if (investorCashflow == null) {
              fundPerformanceUsefulCollectionsWrapper.putInResidualInvestorCashflowMap(cap.getInvestor(),
                  new PartialCashflow(cap.getDate(), cap.getSignedAmount()));
            } else {
              if (cap.getDate().getTime() >= investorCashflow.getDate().getTime()) {
                fundPerformanceUsefulCollectionsWrapper.putInResidualInvestorCashflowMap(cap.getInvestor(),
                    new PartialCashflow(cap.getDate(), cap.getSignedAmount()));
              }

            }

          }

        }

      }
    }

    for (Deal deal : deals) {
      PortfolioPerformanceSimulation dealPerformanceSim = portfolioPerformanceSimulator.calculateDealPerformanceIndicators(deal,
          calculationDate, 1, DataFetchModeEnum.DB).getPortfolioPerformance();
      investedCapital += dealPerformanceSim.getTotalInvested();
      realizedValue += dealPerformanceSim.getDividendsAndInterests() + dealPerformanceSim.getRealizedProceeds();
      unrealizedValue += dealPerformanceSim.getFmv();
    }
    totalValue = realizedValue + unrealizedValue;
    // calculate GrossMoic
    if (Math.abs(totalValue) > 0) {
      grossMoic = totalValue / investedCapital;
    }

    fundGrid.setInvestedCapital(NumericFormatter.formatAmount(investedCapital));
    fundGrid.setRealizedValue(NumericFormatter.formatAmount(realizedValue));
    fundGrid.setUnrealizedValue(NumericFormatter.formatAmount(unrealizedValue));
    fundGrid.setGrossMoic(NumericFormatter.formatRateFloat(grossMoic));
    fundGrid.setTotalValue(NumericFormatter.formatAmount(totalValue));
    //fundDtoList.add(fundGrid);
    fundDtoList.set(fundIndex, fundGrid);
    return fundGrid;
  }

  public void updateFundGridDto(ValuationHistory valuation, FundGridDto fundGrid) {
    fundGrid.setGrossIrr(valuation.getGrossIrr());
    fundGrid.setNetIrr(valuation.getNetIrr());
    fundGrid.setNav(valuation.getNavPTF());
    fundGrid.setRealizedPtfGL(valuation.getRealizedPortfolioGainsLosses());
    fundGrid.setUnrealizedPtfGL(valuation.getUnrealizedPortfolioGainsLosses());
    fundGrid.setInvestedCapital(valuation.getTotalInvestedInPortfolioCompanies());
    fundGrid.setTotalCommitment(valuation.getTotalCommitted());
  }

  public void updateFundPerformanceSimulationDto(ValuationHistory valuation, FundPerformanceSimulationDto simulation) {
    simulation.setDistributed(valuation.getDistributed());
    simulation.setDpi(valuation.getDpi());
    simulation.setPaidIn(valuation.getPaidIn());
    simulation.setResidualValue(valuation.getResidualValue());
    simulation.setRvpi(valuation.getRvpi());
    simulation.setTvpi(valuation.getTvpi());
  }

  @Override
  @Transactional
  public ValuationHistoryDto saveValuationHistory(Long fundId, ValuationParametersDto param,
      FundPerformance performance, Long valuationId) throws FundNotFoundException {
    Fund fund = fundRepository.findById(fundId).orElse(null);
    if (fund == null) {
      throw new FundNotFoundException();
    }
    fund.setAuditField(!fund.isAuditField());
    ValuationHistory valuationHistory = fundMapper.convertToValuationHistory(valuationId, param,
        performance);
    valuationHistory.setFund(fund);
    valuationHistory = valuationRepository.save(valuationHistory);
    aiInsightsService.updateLastEntityUpdateDate(fundId);
    return fundMapper.valuationHistoryToValuationHistoryDto(valuationHistory);
  }

  @Override
  @Transactional
  public ResultListWrapper<ValuationHistoryDto> getValuationHistoryByFundId(Long fundId,
      int pageNumber,
      int itemPerPage, Integer revisionId) {
    int pageSize = itemPerPage;
    List<ValuationHistoryDto> valuations = new ArrayList<ValuationHistoryDto>();
    List<ValuationHistory> valuationDom = getValuationHistoryPageFromRepository(fundId, pageNumber,
        pageSize, revisionId);
    for (ValuationHistory val : valuationDom) {
      valuations.add(fundMapper.valuationHistoryToValuationHistoryDto(val));
    }
    Long count = countValuationHistory(fundId, revisionId);
    return new ResultListWrapper<ValuationHistoryDto>(count, valuations);
  }


  public ResultListWrapper<ValuationHistoryDto> getAllValuationHistoryByFundId(Long fundId, Integer revisionId) {
    List<ValuationHistoryDto> valuations = new ArrayList<ValuationHistoryDto>();
    List<ValuationHistory> valuationDom = getAllValuationHistoryFromRepository(fundId, revisionId);
    for (ValuationHistory val : valuationDom) {
      valuations.add(fundMapper.valuationHistoryToValuationHistoryDto(val));
    }
    Long count = countValuationHistory(fundId, revisionId);
    return new ResultListWrapper<ValuationHistoryDto>(count, valuations);
  }

  List<ValuationHistory> getAllValuationHistoryFromRepository(Long fundId, Integer revisionId) {
    if (revisionId == null) {
      return valuationRepository.findByFundId(fundId);
    } else {
      return valuationRepository.getValuationHistoryAtSpecificRevision(fundId, revisionId);
    }
  }

  List<ValuationHistory> getValuationHistoryPageFromRepository(Long fundId,
      int pageNumber,
      int itemPerPage, Integer revisionId) {
    if (revisionId == null) {
      return valuationRepository
          .findByFundIdOrderByCalculationDate(
              fundId,
              PageRequest.of(pageNumber - 1, itemPerPage)
          )
          .getContent();
    } else {
      return valuationRepository.getValuationHistoryPageAtSpecificRevision(fundId, revisionId,
          pageNumber, itemPerPage);
    }
  }

  Long countValuationHistory(Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return valuationRepository
          .countByFundId(fundId);
    } else {
      return valuationRepository.countValuationHistoryAtSpecificRevision(fundId, revisionId);
    }
  }

  @Override
  public ResultListWrapper<ValuationHistoryDto> getValuationHistory(
      PageRequest pageRequest, SpecificationConfig specificationConfig, ValuationFilterDto filter) {

    ValuationSpecification valuationSpecification =
        filter != null ? new ValuationSpecification(filter) : new ValuationSpecification(new ValuationFilterDto());

    specificationConfig.setSearchFields(
        Arrays.asList("calculationDate", "fund.name", "fund.shortName"));

    Specification<ValuationHistory> specification = Specification
        .where(new EntitySpecification<>(valuationSpecification, specificationConfig));

    specification = specification.and(accessRightsSpecificationService.getFundValuationSpecification());

    List<ValuationHistory> valuationDom = valuationRepository
        .findAll(specification, pageRequest).getContent();

    List<ValuationHistoryDto> valuations = getValuationHistoryDtos(valuationDom);
    Long count = valuationRepository.count(specification);

    return new ResultListWrapper<>(count, valuations);
  }

  public List<ValuationHistoryDto> getValuationHistoryDtos(List<ValuationHistory> valuations) {
    List<ValuationHistoryDto> result = new ArrayList<>();
    Set<OwnedEntityDealOrFundRelated> ownedEntity = new HashSet<>();
    ownedEntity.addAll(valuations);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        null, AccessRightsStaticSectionEnum.FUND_VALUATION);
    for (ValuationHistory val : valuations) {
      ValuationHistoryDto dto = fundMapper.valuationHistoryToValuationHistoryDto(val);
      dto.setPermissionLevel(privilegeMap.getOrDefault(val.getId(), PrivilegeLevelsConstants.NO_ACCESS));
      result.add(dto);
    }
    return result;
  }

  @Override
  public List<ValuationHistoryDto> getValuationHistoryForModel(@NotNull Long fundId) {

    ValuationFilterDto filter= new ValuationFilterDto();
    filter.setFundId(fundId);
    PageRequest pageRequest = PageRequest.of(0,Integer.MAX_VALUE);
    SpecificationConfig specificationConfig =
            new SpecificationConfig("id", "DESC", "", "");

    return getValuationHistory(pageRequest,specificationConfig, filter).getResults().stream().toList();
  }

  @Override
  @Transactional
  public ResultListWrapper<ValuationHistoryDto> getValuationHistoryByInvestor(int pageNumber,
      int itemPerPage) {
    int pageSize = itemPerPage;
    List<ValuationHistoryDto> valuations = new ArrayList<ValuationHistoryDto>();
    Long investorId = sessionBean.getUser().getInvestor().getId();
    List<ValuationHistory> valuationDom = valuationRepository
        .findValuationByInvestor(investorId, PageRequest.of(pageNumber - 1, pageSize)).getContent();
    for (ValuationHistory val : valuationDom) {
      valuations.add(fundMapper.valuationHistoryToValuationHistoryDto(val));
    }
    Long count = valuationRepository.count();
    return new ResultListWrapper<ValuationHistoryDto>(count, valuations);
  }

  @Override
  public List<Date> getAllValuationHistoryDate() {
    return fundCashflowRepository.findValuationDates();
  }

  @Override
  public List<Date> getValuationHistoryDate(Long fundId) {
    return fundCashflowRepository.findValuationDatesByFund(fundId);
  }

  @Override
  public Date getLastValuationHistoryDate() {
    List<Date> dates = fundCashflowRepository.findValuationDates();
    return dates.isEmpty() ? null : dates.get(0);
  }

  @Override
  public ValuationHistoryDto getValuationHistoryRevisionById(Long entityId,
      Integer revisionNumber) {
    ValuationHistory valuationHistory = null;
    if (revisionNumber == null) {
      valuationHistory = valuationRepository.findById(entityId).orElse(null);
    } else {
      valuationHistory = valuationRepository.findRevision(entityId, revisionNumber).get()
          .getEntity();
    }
    return fundMapper.valuationHistoryToValuationHistoryDto(valuationHistory);
  }


}
