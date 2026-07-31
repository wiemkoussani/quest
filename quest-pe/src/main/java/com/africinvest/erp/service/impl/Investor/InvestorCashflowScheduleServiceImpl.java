package com.africinvest.erp.service.impl.Investor;

import com.africinvest.erp.converters.mappers.FundMapper;
import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.PartialCashflow;
import com.africinvest.erp.domain.fund.ValuationHistory;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.notice.DrawdownSubType;
import com.africinvest.erp.domain.notice.DrawdownSubTypeRecord;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleFilter;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleItem;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleParameters;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.enumerations.InvestorCashflowCategoryGroupEnum;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.ValuationHistoryRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.notice.DrawdownSubTypeRepository;
import com.africinvest.erp.service.Investor.IInvestorCashflowScheduleService;
import com.africinvest.utils.CalculationUtils;
import com.africinvest.utils.DateUtils;
import com.africinvest.utils.formatters.NumericFormatter;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class InvestorCashflowScheduleServiceImpl implements IInvestorCashflowScheduleService {

  private static final double HURDLE_RATE = 0.08d;

  private static final double PREF_DPI = 1.00d;

  private static final double COEFF_75P = 0.75d;

  private static final double COEFF_80P = 0.8d;

  private static final double COEFF_20P = 0.2d;

  private static final int YEAR_DAYS_365 = 365;

  @Autowired
  private InvestorRepository investorRepository;

  @Autowired
  private FundRepository fundRepository;

  @Autowired
  private InvestorMapper investorMapper;

  @Autowired
  private FundMapper fundMapper;

  @Autowired
  private DrawdownSubTypeRepository drawdownSubTypeRepository;

  @Autowired
  private ValuationHistoryRepository valuationHistoryRepository;

  @Override
  public InvestorCashflowScheduleParameters getParameters() {
    List<Investor> investors = investorRepository.findAll();
    List<InvestorNameDto> investorNames = investors.stream()
        .map(investorMapper::investorToInvestorNameDto)
        .collect(Collectors.toList());
    List<Fund> funds = fundRepository.findAll();
    List<FundNameDto> fundNames = funds.stream().map(fundMapper::fundToFundNameDto)
        .collect(Collectors.toList());
    InvestorCashflowScheduleParameters params = new InvestorCashflowScheduleParameters();
    params.setFunds(fundNames);
    params.setInvestors(investorNames);
    return params;
  }

  @Override
  public ResultListWrapper<InvestorCashflowScheduleItem> simulateInvestorCashflowSchedule(
      InvestorCashflowScheduleFilter filter) {
    Set<DrawdownSubType> drawdownSubTypes = drawdownSubTypeRepository.findByFundIdAndDateBetweenOrderByDrawdownDate(
        filter.getFund().getId(), new Date(filter.getFromDate()), new Date(filter.getToDate()));
    List<InvestorCashflowScheduleItem> investorCashflowScheduleItemList = new ArrayList<>();
    InvestorCashflowScheduleItem totalOfCashflowSchedule = new InvestorCashflowScheduleItem();
    ValuationHistory lastValuation = valuationHistoryRepository
        .findFirstByFund_IdAndCalculationDateBetweenOrderByCalculationDateDesc(
            filter.getFund().getId(),
            new Date(filter.getFromDate()), new Date(filter.getToDate()));
    InvestorCashflowScheduleItem insertedValuationHistory = null;
    drawdownSubTypes.stream().forEach((DrawdownSubType dr) -> {
      if (lastValuation != null
          && lastValuation.getCalculationDate().getTime() < dr.getDrawdown().getDate().getTime()) {
        InvestorCashflowScheduleItem cfschItem = calculateNextInvestorCashflowScheduleItemIfValuationHistory(
            investorCashflowScheduleItemList, lastValuation, insertedValuationHistory);
        investorCashflowScheduleItemList.add(cfschItem);
        addInvestorCashflowScheduleItemToTotalObject(totalOfCashflowSchedule, cfschItem);
      }
      InvestorCashflowScheduleItem cfschItem = calculateNextInvestorCashflowScheduleItemIfDrawdownSubType(
          investorCashflowScheduleItemList, dr);
      investorCashflowScheduleItemList.add(cfschItem);
      addInvestorCashflowScheduleItemToTotalObject(totalOfCashflowSchedule, cfschItem);
    });
    if (lastValuation != null && insertedValuationHistory == null) {
      InvestorCashflowScheduleItem cfschItem = calculateNextInvestorCashflowScheduleItemIfValuationHistory(
          investorCashflowScheduleItemList, lastValuation, insertedValuationHistory);
      investorCashflowScheduleItemList.add(cfschItem);
      addInvestorCashflowScheduleItemToTotalObject(totalOfCashflowSchedule, cfschItem);
    }
    ObjectMapper m = new ObjectMapper();
    Map<String, Object> totalScheduleMap = m.convertValue(totalOfCashflowSchedule, Map.class);
    ResultListWrapper<InvestorCashflowScheduleItem> result = new ResultListWrapper<InvestorCashflowScheduleItem>(
        (long) investorCashflowScheduleItemList.size(), investorCashflowScheduleItemList);
    result.setTotals(totalScheduleMap);
    return result;
  }

  private InvestorCashflowScheduleItem addInvestorCashflowScheduleItemToTotalObject(
      InvestorCashflowScheduleItem total, InvestorCashflowScheduleItem schItem) {
    total.setContribution(total.getContribution() + schItem.getContribution());
    total.setRecDistribution(total.getRecDistribution() + schItem.getContribution());
    total.setNonRecDistribution(total.getNonRecDistribution() + schItem.getNonRecDistribution());
    total.setEqualization(total.getEqualization() + schItem.getEqualization());
    total.setNav(total.getNav() + schItem.getNav());
    total.setOverallAmount(total.getOverallAmount() + schItem.getOverallAmount());
    total.setNetProceds(total.getNetProceds() + schItem.getNetProceds());
    total.setCbm(total.getCbm() + schItem.getCbm());
    total.setCfToInvestor(total.getCfToInvestor() + schItem.getCfToInvestor());
    return total;
  }

  private InvestorCashflowScheduleItem calculateNextInvestorCashflowScheduleItemIfDrawdownSubType(
      List<InvestorCashflowScheduleItem> previnvestorCashflowScheduleItems,
      DrawdownSubType drawdownSubType) {
    InvestorCashflowScheduleItem investorCashflowScheduleItem = new InvestorCashflowScheduleItem();
    investorCashflowScheduleItem.setDate(drawdownSubType.getDrawdown().getDate());
    investorCashflowScheduleItem.setOverallAmount(getSignedAmount(drawdownSubType));
    investorCashflowScheduleItem.setDrawdownName(drawdownSubType.getDrawdown().getLabel());
    investorCashflowScheduleItem.setDrawdownSubTypeName(drawdownSubType.getLabel());
    investorCashflowScheduleItem
        .setDrawdownSubTypeCategory(
            drawdownSubType.getInvestorCashflowType().getCategory().toString());
    investorCashflowScheduleItem = decomposeOverallAmount(drawdownSubType,
        investorCashflowScheduleItem);
    investorCashflowScheduleItem = calculateInvestorScheduleItemIndicators(
        previnvestorCashflowScheduleItems,
        investorCashflowScheduleItem);
    return investorCashflowScheduleItem;
  }

  private InvestorCashflowScheduleItem calculateNextInvestorCashflowScheduleItemIfValuationHistory(
      List<InvestorCashflowScheduleItem> previnvestorCashflowScheduleItems,
      ValuationHistory valuationHistory,
      InvestorCashflowScheduleItem insertedValuationHistory) {
    InvestorCashflowScheduleItem investorCashflowScheduleItem = new InvestorCashflowScheduleItem();
    investorCashflowScheduleItem.setDate(valuationHistory.getCalculationDate());
    investorCashflowScheduleItem.setOverallAmount(valuationHistory.getNavAL());
    investorCashflowScheduleItem.setNav(valuationHistory.getNavAL());
    investorCashflowScheduleItem = calculateInvestorScheduleItemIndicators(
        previnvestorCashflowScheduleItems,
        investorCashflowScheduleItem);
    insertedValuationHistory = investorCashflowScheduleItem;
    return investorCashflowScheduleItem;
  }

  private InvestorCashflowScheduleItem calculateInvestorScheduleItemIndicators(
      List<InvestorCashflowScheduleItem> previnvestorCashflowScheduleItems,
      InvestorCashflowScheduleItem investorCashflowScheduleItem) {
    InvestorCashflowScheduleItem prevCfScheduleItem =
        previnvestorCashflowScheduleItems.isEmpty() ? null
            : previnvestorCashflowScheduleItems.get(previnvestorCashflowScheduleItems.size() - 1);
    investorCashflowScheduleItem = calculateSumOfCashflows(prevCfScheduleItem,
        investorCashflowScheduleItem);
    investorCashflowScheduleItem = calculateEffectiveIRR(previnvestorCashflowScheduleItems,
        investorCashflowScheduleItem);
    investorCashflowScheduleItem = calculateDpiToDate(investorCashflowScheduleItem);
    investorCashflowScheduleItem = calculateNetProceeds(prevCfScheduleItem,
        investorCashflowScheduleItem);
    investorCashflowScheduleItem = calculateCarriedInterestEligibility(
        investorCashflowScheduleItem);
    investorCashflowScheduleItem = calculateCashflowToInvestor(previnvestorCashflowScheduleItems,
        investorCashflowScheduleItem);
    investorCashflowScheduleItem = calculateNPV(previnvestorCashflowScheduleItems,
        investorCashflowScheduleItem);
    investorCashflowScheduleItem = calculateFV(previnvestorCashflowScheduleItems,
        investorCashflowScheduleItem);
    investorCashflowScheduleItem = calculateCBM(investorCashflowScheduleItem);
    investorCashflowScheduleItem = calculateCfToOvercomeHR(investorCashflowScheduleItem);
    investorCashflowScheduleItem = calculateTotalCI(previnvestorCashflowScheduleItems,
        investorCashflowScheduleItem);
    investorCashflowScheduleItem = caclculateCBMPercentage(investorCashflowScheduleItem);
    investorCashflowScheduleItem = caclculateCFCIDate(investorCashflowScheduleItem);
    return investorCashflowScheduleItem;
  }

  private Double getSignedAmount(DrawdownSubType drawdownSubType) {
    return drawdownSubType.getAmount() * (-1);
  }

  private Double getSignedAmount(DrawdownSubTypeRecord drawdownSubTypeRecord) {
    return drawdownSubTypeRecord.getAmount() * (-1);
  }

  private InvestorCashflowScheduleItem decomposeOverallAmount(DrawdownSubType drawdownSubType,
      InvestorCashflowScheduleItem investorCashflowScheduleItem) {
    InvestorCashflowCategoryGroupEnum group = drawdownSubType.getInvestorCashflowType()
        .getCategory()
        .getInvestorCashflowCategoryGroup();
    if (group.equals(InvestorCashflowCategoryGroupEnum.CONTRIBUTION)) {
      investorCashflowScheduleItem.setContribution(getSignedAmount(drawdownSubType));
    } else if (group.equals(InvestorCashflowCategoryGroupEnum.EQUALISATION)) {
      investorCashflowScheduleItem.setEqualization(getSignedAmount(drawdownSubType));
    } else if (group.equals(InvestorCashflowCategoryGroupEnum.DISTRIBUTION)) {
      double recallableAmount = drawdownSubType.getRecords().stream().filter(r -> r.isRecallable())
          .mapToDouble(r -> getSignedAmount(r)).sum();
      double nonRecallableAmount = drawdownSubType.getRecords().stream()
          .filter(r -> !r.isRecallable())
          .mapToDouble(r -> getSignedAmount(r)).sum();
      investorCashflowScheduleItem.setRecDistribution(recallableAmount);
      investorCashflowScheduleItem.setNonRecDistribution(nonRecallableAmount);
    }
    return investorCashflowScheduleItem;
  }

  private InvestorCashflowScheduleItem calculateEffectiveIRR(
      List<InvestorCashflowScheduleItem> prevInvestorCashflowScheduleItems,
      InvestorCashflowScheduleItem investorCfScheduleItem) {
    List<PartialCashflow> cashflows = prevInvestorCashflowScheduleItems.stream().map(item -> {
      return new PartialCashflow(item.getDate(), item.getOverallAmount());
    }).collect(Collectors.toList());
    cashflows.add(new PartialCashflow(investorCfScheduleItem.getDate(),
        investorCfScheduleItem.getOverallAmount()));
    Double irr = CalculationUtils.calculateIRR(cashflows);
    return investorCfScheduleItem;
  }

  private InvestorCashflowScheduleItem calculateSumOfCashflows(
      InvestorCashflowScheduleItem prevInvestorCfScheduleItem,
      InvestorCashflowScheduleItem investorCfScheduleItem) {
    investorCfScheduleItem.setSumOfContributions(
        (prevInvestorCfScheduleItem == null ? 0
            : prevInvestorCfScheduleItem.getSumOfContributions())
            + investorCfScheduleItem.getContribution());
    investorCfScheduleItem.setSumOfNonRecDistributions(
        (prevInvestorCfScheduleItem == null ? 0
            : prevInvestorCfScheduleItem.getSumOfNonRecDistributions())
            + investorCfScheduleItem.getNonRecDistribution());
    investorCfScheduleItem
        .setSumOfNav(
            (prevInvestorCfScheduleItem == null ? 0 : prevInvestorCfScheduleItem.getSumOfNav())
                + investorCfScheduleItem.getNav());
    return investorCfScheduleItem;
  }

  private InvestorCashflowScheduleItem calculateDpiToDate(
      InvestorCashflowScheduleItem investorCfScheduleItem) {
    if (Math.abs(investorCfScheduleItem.getSumOfContributions()) > 0) {
      Double dpi = -NumericFormatter.formatMultipleDouble(
          ((investorCfScheduleItem.getSumOfNonRecDistributions()
              + investorCfScheduleItem.getSumOfNav())
              / investorCfScheduleItem.getSumOfContributions()));
      investorCfScheduleItem.setDpi(dpi);
    }

    return investorCfScheduleItem;
  }

  private InvestorCashflowScheduleItem calculateNetProceeds(
      InvestorCashflowScheduleItem prevInvestorCfScheduleItem,
      InvestorCashflowScheduleItem investorCashflowScheduleItem) {
    investorCashflowScheduleItem
        .setNetProceds(
            (prevInvestorCfScheduleItem == null ? 0 : prevInvestorCfScheduleItem.getNetProceds())
                + investorCashflowScheduleItem.getOverallAmount());
    return investorCashflowScheduleItem;
  }

  private InvestorCashflowScheduleItem calculateCarriedInterestEligibility(
      InvestorCashflowScheduleItem investorCashflowScheduleItem) {
    Double dpiToDate = investorCashflowScheduleItem.getDpi();
    Double effectiveIRR = investorCashflowScheduleItem.getEffectiveIRR();
    investorCashflowScheduleItem.setCarriedInterestEligibility(
        dpiToDate != null && effectiveIRR != null && dpiToDate > PREF_DPI
            && effectiveIRR > HURDLE_RATE);
    return investorCashflowScheduleItem;
  }

  private InvestorCashflowScheduleItem calculateCashflowToInvestor(
      List<InvestorCashflowScheduleItem> prevInvCfScheduleItems,
      InvestorCashflowScheduleItem invCfScheduleItem) {
    double cfToInvestor;
    if (invCfScheduleItem.isCarriedInterestEligibility()
        && invCfScheduleItem.getOverallAmount() > 0) {
      double sumOfCarriedInterest = prevInvCfScheduleItems.stream()
          .map(InvestorCashflowScheduleItem::getTotalCarriedInterest)
          .reduce((double) 0, (a, b) -> a + b);
      if (sumOfCarriedInterest < COEFF_20P * invCfScheduleItem.getNetProceds()) {
        if (COEFF_75P * invCfScheduleItem.getCbm() + sumOfCarriedInterest < COEFF_20P
            * invCfScheduleItem.getNetProceds()) {
          cfToInvestor = (invCfScheduleItem.getCashflowToOvercomeHR() > 0)
              ? invCfScheduleItem.getCashflowToOvercomeHR()
              : 0;

        } else {
          cfToInvestor =
              invCfScheduleItem.getOverallAmount() - invCfScheduleItem.getTotalCarriedInterest();
        }

      } else {
        cfToInvestor =
            COEFF_80P * invCfScheduleItem.getCbm() + invCfScheduleItem.getCashflowToOvercomeHR();
      }
    } else {
      cfToInvestor = invCfScheduleItem.getOverallAmount();
    }

    invCfScheduleItem.setCfToInvestor(cfToInvestor);
    return invCfScheduleItem;
  }

  private InvestorCashflowScheduleItem calculateNPV(
      List<InvestorCashflowScheduleItem> prevInvCfScheduleItems,
      InvestorCashflowScheduleItem invCfScheduleItem) {
    double npv, npvF = 0;
    if (!prevInvCfScheduleItems.isEmpty()) {
      Date firstDate = prevInvCfScheduleItems.get(0).getDate();
      npv = prevInvCfScheduleItems.stream()
          .map(x -> x.getCfToInvestor() / Math.pow((1 + HURDLE_RATE),
              (double) (ChronoUnit.DAYS.between(DateUtils.convertToLocalDate(firstDate),
                  (DateUtils.convertToLocalDate(x.getDate())))) / YEAR_DAYS_365))
          .reduce((double) 0, (s, x) -> s + x);
      npvF = NumericFormatter.formatAmount(npv);
    }
    npvF = npvF * -1;
    invCfScheduleItem.setNpv(npvF);
    return invCfScheduleItem;
  }

  private InvestorCashflowScheduleItem calculateFV(
      List<InvestorCashflowScheduleItem> prevInvCfScheduleItems,
      InvestorCashflowScheduleItem invCfScheduleItem) {
    double fv;
    float fvF = 1.00f;
    if (!prevInvCfScheduleItems.isEmpty()) {
      Date firstDate = prevInvCfScheduleItems.get(0).getDate();
      fv = Math.pow((1 + HURDLE_RATE),
          (double) (ChronoUnit.DAYS.between(DateUtils.convertToLocalDate(firstDate),
              DateUtils.convertToLocalDate(invCfScheduleItem.getDate()))) / YEAR_DAYS_365);
      fvF = NumericFormatter.formatRateFloat(fv);
    }
    invCfScheduleItem.setFv(fvF);
    return invCfScheduleItem;
  }

  private InvestorCashflowScheduleItem calculateCfToOvercomeHR(
      InvestorCashflowScheduleItem invCfScheduleItem) {
    Double npv = invCfScheduleItem.getNpv();
    Float fv = invCfScheduleItem.getFv();
    if (npv != null && fv != null) {
      invCfScheduleItem.setCashflowToOvercomeHR(NumericFormatter.formatAmount(npv * fv));
    }
    return invCfScheduleItem;
  }

  private InvestorCashflowScheduleItem calculateCBM(
      InvestorCashflowScheduleItem invCfScheduleItem) {
    double cbm = 0;
    if (invCfScheduleItem.isCarriedInterestEligibility()
        && invCfScheduleItem.getOverallAmount() > 0) {
      cbm = (invCfScheduleItem.getCashflowToOvercomeHR() > 0)
          ? invCfScheduleItem.getOverallAmount() - invCfScheduleItem.getCashflowToOvercomeHR()
          : invCfScheduleItem.getOverallAmount();
    }
    invCfScheduleItem.setCbm(cbm);
    return invCfScheduleItem;
  }

  private InvestorCashflowScheduleItem calculateTotalCI(
      List<InvestorCashflowScheduleItem> prevInvCfScheduleItems,
      InvestorCashflowScheduleItem invCfScheduleItem) {
    double totalCI;
    if (invCfScheduleItem.isCarriedInterestEligibility()) {
      double sumOfCarriedInterest = prevInvCfScheduleItems.stream()
          .map(InvestorCashflowScheduleItem::getTotalCarriedInterest)
          .reduce((double) 0, (a, b) -> a + b);
      if (sumOfCarriedInterest < COEFF_20P * invCfScheduleItem.getNetProceds()) {
        if (COEFF_75P * invCfScheduleItem.getCbm() + sumOfCarriedInterest < COEFF_20P
            * invCfScheduleItem.getNetProceds()) {
          totalCI = COEFF_75P * invCfScheduleItem.getCbm();
        } else {
          totalCI = COEFF_20P * invCfScheduleItem.getNetProceds() - sumOfCarriedInterest;
        }
      } else {
        totalCI = COEFF_20P * invCfScheduleItem.getCbm();
      }
    } else {
      totalCI = 0;
    }
    invCfScheduleItem.setTotalCarriedInterest(totalCI);
    return invCfScheduleItem;
  }

  private InvestorCashflowScheduleItem caclculateCBMPercentage(
      InvestorCashflowScheduleItem invCfScheduleItem) {
    double cbmPercentage = 0;
    if (Math.abs(invCfScheduleItem.getTotalCarriedInterest()) > 0) {
      cbmPercentage = invCfScheduleItem.getCbm() / invCfScheduleItem.getTotalCarriedInterest();
    }
    invCfScheduleItem.setCbmPercentage(cbmPercentage);
    return invCfScheduleItem;
  }

  private InvestorCashflowScheduleItem caclculateCFCIDate(
      InvestorCashflowScheduleItem invCfScheduleItem) {
    Date cfciDate = null;
    if (invCfScheduleItem.getTotalCarriedInterest() > 0) {
      cfciDate = invCfScheduleItem.getDate();
    }
    invCfScheduleItem.setCfciDate(cfciDate);
    return invCfScheduleItem;
  }
}
