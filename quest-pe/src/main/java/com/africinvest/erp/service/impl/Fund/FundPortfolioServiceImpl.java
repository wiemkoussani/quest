package com.africinvest.erp.service.impl.Fund;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.DealCompanyMapper;
import com.africinvest.erp.converters.mappers.DealMapper;
import com.africinvest.erp.converters.mappers.DealOverviewMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.deal.DealPortfolioInformationDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.fund.PortfolioPerformanceSimulationIRR;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.PortfolioHistoryRepository;
import com.africinvest.erp.repository.deal.PortfolioPerformanceSimulationHistoryRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.erp.service.Fund.IFundPerformanceSimulator;
import com.africinvest.erp.service.Fund.IFundPortfolioService;
import com.africinvest.erp.service.Fund.IPortfolioSpecificationProvider;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.erp.views.DealView;
import com.africinvest.utils.comparators.PartialCashflowComparator;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViewSetting;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundPortfolioServiceImpl implements IFundPortfolioService {


  public static final int MONTHS_BEFORE_VALUATION = 3;
  public static final int QUARTER_INCREMENT = 2;
  private final DealRepository dealRepository;
  private final IPortfolioPerformanceSimulator portfolioSimulator;
  private final DealOverviewMapper dealOverviewMapper;
  private final DealMapper dealMapper;
  private final SessionBean sessionBean;
  private final FundCashflowRepository fundCashflowRepository;
  private final InvestementCashflowTypeRepository investementCashflowTypeRepository;
  private final PortfolioPerformanceSimulationHistoryRepository portfolioPerformanceSimulationHistoryRepository;
  private final FundUtilsService fundUtilsService;
  private final PortfolioHistoryRepository portfolioHistoryRepository;
  private final IForexService forexService;
  private final IPortfolioSpecificationProvider portfolioSpecificationProvider;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private final EntityManager entityManager;
  private final IPortfolioPerformanceSimulator portfolioPerformanceSimulator;
  private final EntityViewManager entityViewManager;
  private final CriteriaBuilderFactory criteriaBuilderFactory;
  private final IFundPerformanceSimulator fundPerformanceSimulator;
  private final DealCompanyMapper dealCompanyMapper;
  private PartialCashflowComparator partialCashflowComparator = new PartialCashflowComparator();
  @Value("${application.realizedPercentageEquityCalculationMethod}")
  private RealizedPercentageCalculationForEquityMethodEnum realizedPercentageEquityCalculationMethod;
  @Value("${application.realizedAmountsCalculationMethod}")
  private RealizedAmountsCalculationMethodEnum realizedAmountsCalculationMethod;
  @Value("${application.divAndIntCalculationMethod}")
  private DivAndIntCalculationMethodEnum divAndIntCalculationMethod;

  protected List<Long> findDealIds(Specification<Deal> specification) {
    final CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    final CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);
    final Root<Deal> root = criteriaQuery.from(Deal.class);
    criteriaQuery.where(specification.toPredicate(root, criteriaQuery, criteriaBuilder));
    final CriteriaQuery<Long> select = criteriaQuery.select(root.get("id"));

    return entityManager.createQuery(select).getResultList();
  }

  protected List<Long> findDealIdsWithPagination(Specification<Deal> specification,
      Pageable pageable) {

    CriteriaBuilder cb = entityManager.getCriteriaBuilder();
    CriteriaQuery<Long> cq = cb.createQuery(Long.class);
    Root<Deal> root = cq.from(Deal.class);

    cq.select(root.get("id"));
    cq.where(specification.toPredicate(root, cq, cb));

    TypedQuery<Long> query = entityManager.createQuery(cq);

    query.setFirstResult((int) pageable.getOffset());
    query.setMaxResults(pageable.getPageSize());

    return query.getResultList();
  }

  @Override
  public ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getDealPortfolioPage(DealPortfolioFilterDto filter, PageRequest page,
      SpecificationConfig specificationConfig, int fcy, Date date, String displayedFollowOn, String portfolioType)
      throws IllegalStatementException {

    Specification<Deal> specification =
        Specification.where(
            new EntitySpecification<>(
                this.portfolioSpecificationProvider.getInPortfolioDealSpecification(
                    filter, displayedFollowOn, portfolioType, specificationConfig),
                specificationConfig));
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getPermissionType(AccessRightsModuleEnum.PIPELINE, PrivilegeLevelsConstants.LIST_ACCESS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccess(sessionBean.getUserId(), PrivilegeLevelsConstants.LIST_ACCESS,
            AccessRightsModuleEnum.PIPELINE));
    List<Long> dealIds = findDealIds(specification.and(accessRightsDealSpecification));

    List<DealProjection> dealProjections = dealRepository.findDealProjections(dealIds);
    PortfolioTotalsCalculatorTask totalsCalculatorTask = new PortfolioTotalsCalculatorTask(dealProjections, date, fcy
        , portfolioPerformanceSimulator, realizedPercentageEquityCalculationMethod, realizedAmountsCalculationMethod,
        divAndIntCalculationMethod, forexService);
    Thread totalsThread = new Thread(totalsCalculatorTask);
    totalsThread.start();

    List<Long> pagedDealIds = findDealIdsWithPagination(specification.and(accessRightsDealSpecification), page);

    List<DealView> dealViews = getDealPortfolioViewByIds(pagedDealIds);
    List<Deal> deals = dealViews.stream().map(dealMapper::dealViewDtoToDeal).toList();
    ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> result = calculateDealPortfolio(deals, fcy, date);
    Long count = dealRepository.count(specification.and(accessRightsDealSpecification));
    result.setCount(count);

    try {
      totalsThread.join();
    } catch (InterruptedException e) {
      throw new RuntimeException(e);
    }
    result.setTotals(totalsCalculatorTask.getTotals());

    return result;

  }

  public List<DealView> getDealPortfolioViewByIds(List<Long> ids) {

    com.blazebit.persistence.CriteriaBuilder<Deal> cb = criteriaBuilderFactory.create(entityManager, Deal.class);

    com.blazebit.persistence.CriteriaBuilder<DealView> viewCriteriaBuilder = entityViewManager.applySetting(
        EntityViewSetting.create(DealView.class), cb);

    cb.where("id").in(ids);
    Set<DealView> dealViews = new HashSet<>(viewCriteriaBuilder.getResultList());
    Map<Long, DealView> dealViewMap = dealViews.stream()
        .collect(Collectors.toMap(DealView::getId, dealView -> dealView));

    List<DealView> sortedDealViews = ids.stream()
        .map(dealViewMap::get)
        .collect(Collectors.toList());

    return sortedDealViews;
  }


  @Override
  @Transactional
  public ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getFilteredDealPortfolio(int page, Date calculationDate,
      DealPortfolioFilterDto filter, int lfcy, int itemsPerPage) throws IllegalStatementException {
    ResultListWrapper<Deal> deals = fundUtilsService.extractDeals(page, filter, itemsPerPage, false);
    return fundUtilsService.simulatePortfolioDealsPerformance(deals, calculationDate, lfcy);
  }

  public ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> calculateDealPortfolio(List<Deal> deals, int fcy, Date date)
      throws IllegalStatementException {

    return calculateDealPortfolio(deals, fcy, date, dealOverviewMapper::dealToDealPortfolioWithPerformanceSimulationDto);

  }

  private Date getCalculationDate(Long calculationDate) {
    Date date;
    if (calculationDate == null) {
      date = fundPerformanceSimulator.getLastValuationHistoryDate() == null ? new Date()
          : fundPerformanceSimulator.getLastValuationHistoryDate();
    } else {
      date = new Date(calculationDate);
    }
    return date;
  }

  @Override
  public ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> calculateDealPortfolio(List<Deal> deals, int fcy, Date date,
      Function<Deal, DealPortfolioWithPerformanceSimulationDto> mapper) throws IllegalStatementException {
    if (date == null) {
      date = getCalculationDate(null);
    }
    List<DealPortfolioWithPerformanceSimulationDto> dealDto = new ArrayList<>();
    List<PartialCashflow> partialCashflows = new ArrayList<>();
    List<PartialCashflow> unrealizedPartialCashflows = new ArrayList<>();
    List<PartialCashflow> allPartialCashflows = new ArrayList<>();
    List<PortfolioPerformanceSimulationIRR> perfListWithIRR = new ArrayList<>();
    for (Deal deal : deals) {
      DealPortfolioWithPerformanceSimulationDto dealPortfolio = mapper.apply(deal);
      PortfolioPerformanceSimulationIRR simulation = portfolioSimulator.simulatePortfolioPerformance(deal, date, fcy, DataFetchModeEnum.DB);
      perfListWithIRR.add(simulation);
      PortfolioPerformanceSimulation performance = simulation.getPortfolioPerformance();
      partialCashflows.addAll(simulation.getPartialCashflows());
      allPartialCashflows.addAll(simulation.getAllPartialCashflows());
      unrealizedPartialCashflows.addAll(simulation.getUnrealizedPartialCashflows());
      dealPortfolio.setPortfolioSimulation(performance);
      dealPortfolio.setPortfolioInformation(getPortfolioInformationByDeal(deal));
      dealDto.add(dealPortfolio);

    }
    ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> result = new ResultListWrapper<>(0L, dealDto);
/*
    Map<String, Object> totalResult = calculateTotalPortfolioPerformance(perfListWithIRR);
    result.setTotals(totalResult);
*/
    return result;

  }

  private DealPortfolioInformationDto getPortfolioInformationByDeal(Deal deal) {
    DealPortfolioInformationDto dto = new DealPortfolioInformationDto();
    Date lastQuarterDay = Date.from(getlastQuarterDate().atStartOfDay(ZoneId.systemDefault()).toInstant());
    dto.setMissedValuationQuarter(checkMissedValuationQuarter(deal, lastQuarterDay));
    dto.setMissedValuationTransaction(checkMissedTransactionType(deal, lastQuarterDay));
    dto.setMissedOverrideSimulation(checkCashflowDateInManualOverrideMode(deal));
    dto.setMissedInformation(
        (boolean) dto.getMissedValuationQuarter().get("missedValuationQuarter") || (boolean) dto.getMissedOverrideSimulation()
            .get("missedOverrideHistory"));
    return dto;
  }


  private Map<String, Object> checkMissedValuationQuarter(Deal deal, Date date) {
    LocalDate localDate = LocalDate.now();
    localDate = localDate.minusMonths(MONTHS_BEFORE_VALUATION);
    Map<String, Object> result = new HashMap<>();
    result.put("missedValuationQuarter", false);
    result.put("lastQuarter", "Q" + localDate.get(IsoFields.QUARTER_OF_YEAR) + " " + localDate.getYear());
    result.put("missedValuationQuarter", fundCashflowRepository.findByFundIdAndCompanyIdAndTransactionNatureTypeAndDate(
        deal.getFirstInvestment().getInvestmentEntity().getId(), deal.getCompany().getId(), CashflowTypeEnum.VALUATION, date).isEmpty());
    return result;
  }

  private Map<String, Object> checkMissedTransactionType(Deal deal, Date lastQuarterDate) {
    Map<String, Object> result = new HashMap<>();
    result.put("missedTransactionType", false);
    result.put("transactionType", "");
    List<InvestementCashflowType> investementCashflowTypes = investementCashflowTypeRepository.findByTypeAndActiveTrueOrderBySortRankAsc(
        CashflowTypeEnum.VALUATION);
    List<FundCashflow> fundCashflows = fundCashflowRepository.findByFundIdAndCompanyIdAndTransactionNatureTypeAndDate(
        deal.getFirstInvestment().getInvestmentEntity().getId(), deal.getCompany().getId(), CashflowTypeEnum.VALUATION, lastQuarterDate);
    List<String> fundCashflowsCode = fundCashflows.stream().map(fundCashflow -> fundCashflow.getTransactionNature().getCode())
        .collect(Collectors.toList());
    final boolean[] exist = {true};
    investementCashflowTypes.stream().forEach(investementCashflowType -> {
      exist[0] = exist[0] && fundCashflowsCode.contains(investementCashflowType.getCode());
      if (!fundCashflowsCode.contains(investementCashflowType.getCode())) {
        result.put("transactionType", result.get("transactionType").toString().concat(investementCashflowType.getCode() + " "));
      }
    });
    result.put("missedTransactionType", !exist[0]);
    return result;
  }

  private LocalDate getlastQuarterDate() {
    LocalDate localDate = LocalDate.now();
    LocalDate firstDayOfQuarter = localDate.with(localDate.getMonth().firstMonthOfQuarter()).with(TemporalAdjusters.firstDayOfMonth());
    firstDayOfQuarter.plusMonths(QUARTER_INCREMENT).with(TemporalAdjusters.lastDayOfMonth());
    return firstDayOfQuarter.minusDays(1);
  }


  private Map<String, Object> checkCashflowDateInManualOverrideMode(Deal deal) {
    Map<String, Object> result = new HashMap<>();
    result.put("missedOverrideHistory", false);
    result.put("lastManualDate", null);
    if (portfolioHistoryRepository.findByDealIdAndForcedIndicatorsIsTrue(deal.getId()).isPresent()) {
      PortfolioHistory portfolioHistory = portfolioHistoryRepository.findByDealId(deal.getId()).orElse(null);
      PortfolioPerformanceSimulationHistory simulationHistory = portfolioPerformanceSimulationHistoryRepository.findFirstByPortfolioHistoryIdOrderByCalculationDateDesc(
          portfolioHistory.getId());
      Long historyMaxDate = simulationHistory != null ? simulationHistory.getCalculationDate().getTime() : 0;
      FundCashflow cashflow = fundCashflowRepository.findFirstByFundIdAndCompanyIdOrderByDateDesc(
          deal.getFirstInvestment().getInvestmentEntity().getId(), deal.getCompany().getId()).orElse(null);
      Long cashflowMaxDate = cashflow != null ? cashflow.getDate().getTime() : 0;
      result.put("missedOverrideHistory", cashflowMaxDate > historyMaxDate);
      result.put("lastManualDate", historyMaxDate);
    }
    return result;
  }

}
