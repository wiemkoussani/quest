package com.africinvest.erp.service.impl.Fund;


import static java.lang.Math.min;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.SubFundMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.SubFundDto;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.fund.CapitalCallAndDistRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.SubFundRepository;
import com.africinvest.erp.repository.specification.SubFundSpecification;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import com.africinvest.erp.service.Fund.ISubFundService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import lombok.RequiredArgsConstructor;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class SubFundServiceImp implements ISubFundService {


  public static final double EPSILON = 1e-9;
  public static final Pattern VARIABLE_PATTERN =
      Pattern.compile("\\b[A-Za-z_][A-Za-z0-9_]*(?:\\.[A-Za-z_][A-Za-z0-9_]*)*\\b");

  private final SubFundRepository subFundRepository;
  private final SubFundMapper subFundMapper;
  private final CapitalCallAndDistRepository capitalCallRepo;
  private final FundRepository fundRepository;
  private final FundCashflowRepository fundCashflowRepository;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final IComplianceRuleService ruleService;


  public static int getpreLiquidationOpeningYear(Date date) {
    if (date == null) {
      return Integer.MAX_VALUE;
    } else {
      LocalDate localDate = date.toInstant()
          .atZone(ZoneId.systemDefault()).toLocalDate();
      if (localDate.getMonthValue() == 1 && localDate.getDayOfMonth() == 1) {
        return localDate.getYear() - 1;
      }

      return localDate.getYear();
    }
  }

  public static void incrementEffectiveEmploymentAmount(Map<Long, BigDecimal> effectiveEmploymentAmountMap, Long key,
      double cashflowAmount) {
    if (!effectiveEmploymentAmountMap.containsKey(key)) {
      effectiveEmploymentAmountMap.put(key, BigDecimal.valueOf(0));
    }
    effectiveEmploymentAmountMap.put(key, effectiveEmploymentAmountMap.get(key).add(BigDecimal.valueOf(cashflowAmount)));
  }

  public static double getCashflowAmount(FundCashflow cashflow) {
    double cashflowAmount = 0.0d;
    String investmentValueExpression = null;
    if (cashflow != null && cashflow.getTransactionNature() != null) {
      investmentValueExpression = cashflow.getTransactionNature().getInvestmentValueExpression();
    }

    if (investmentValueExpression != null && !investmentValueExpression.isEmpty()) {

      List<String> variablesList = extractVariables(investmentValueExpression);
      Map<String, Double> variableValuesMap = getvariableValuesMapFromCashflow(cashflow, variablesList, CurrencyEnum.FUND);
      cashflowAmount = evaluateFormula(investmentValueExpression, variableValuesMap);

    }
    return cashflowAmount;
  }

  public static Map<String, Double> getvariableValuesMapFromCashflow(FundCashflow cashflow, List<String> variablesList,
      CurrencyEnum currency) {
    Map<String, Double> variableValuesMap = new HashMap<>();
    if (cashflow != null && cashflow.getCashflowFieldValues() != null) {
      cashflow.getCashflowFieldValues().forEach(cashflowFieldValue -> {
        if (cashflowFieldValue != null && cashflowFieldValue.getCashflowField() != null) {
          if (variablesList.contains(cashflowFieldValue.getCashflowField().getLabelKey())) {
            String key = cashflowFieldValue.getCashflowField().getLabelKey();
            if (CashflowFieldTypeEnum.NUMBER.equals(cashflowFieldValue.getCashflowField().getFieldType())) {
              if (cashflowFieldValue.getValues() != null && !cashflowFieldValue.getValues().isEmpty()) {
                double value = Double.parseDouble(cashflowFieldValue.getValues().get(0).getValue());
                variableValuesMap.put(key, value);
              }

            } else if (CashflowFieldTypeEnum.MULTICURRENCY.equals(cashflowFieldValue.getCashflowField().getFieldType())) {
              if (cashflowFieldValue.getValues() != null && !cashflowFieldValue.getValues().isEmpty()) {
                double value = 0.0;
                if (CurrencyEnum.FUND.equals(currency)) {
                  value = cashflowFieldValue.getValues().get(0).getAmountValue().getAmountFC().doubleValue();
                }
                if (CurrencyEnum.COMPANY.equals(currency)) {
                  value = cashflowFieldValue.getValues().get(0).getAmountValue().getAmountCC().doubleValue();
                }
                if (CurrencyEnum.INSTRUMENT.equals(currency)) {
                  value = cashflowFieldValue.getValues().get(0).getAmountValue().getAmountIC().doubleValue();
                }

                variableValuesMap.put(key, value);

              }
            }
          }
        }

      });
    }

    return variableValuesMap;
  }

  public static double evaluateFormula(String formula, Map<String, Double> variables) {
    try {
      Expression expression = new ExpressionBuilder(formula)
          .variables(variables.keySet())
          .build();
      variables.forEach(expression::setVariable);
      return expression.evaluate();
    } catch (Exception e) {
      throw new IllegalArgumentException("Formule invalide ou variable manquante : " + formula, e);
    }
  }

  public static List<String> extractVariables(String formula) {
    if (formula == null || formula.isBlank()) {
      return List.of();
    }

    List<String> variables = new ArrayList<>();
    Matcher matcher = VARIABLE_PATTERN.matcher(formula);

    while (matcher.find()) {
      variables.add(matcher.group());
    }

    return variables;
  }

  public static BigDecimal safeDivide(
      BigDecimal numerator,
      Double denominator
  ) {
    if (numerator == null || denominator == null || Math.abs(denominator) < EPSILON) {
      return null;
    }

    return numerator.divide(
        BigDecimal.valueOf(denominator),
        10,
        RoundingMode.HALF_UP
    );
  }

  public static BigDecimal safeRatio(
      BigDecimal numerator,
      Double denominator
  ) {
    BigDecimal result = safeDivide(numerator, denominator);
    if (result == null) {
      return null;
    }
    return result.multiply(BigDecimal.valueOf(100));
  }

  public static BigDecimal parsePercentageToRatio(String value) {
    if (value == null) {
      return null;
    }

    String cleaned = value.trim().replace(" ", "");

    if (!cleaned.endsWith("%")) {
      return null;
    }

    try {
      String numericPart = cleaned.substring(0, cleaned.length() - 1);
      BigDecimal percentage = new BigDecimal(numericPart);
      return percentage.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
    } catch (NumberFormatException e) {
      return null;
    }
  }

  @Scheduled(fixedRate = 5 * 60 * 1000)
  @Transactional
  public void updateSubFundsByLatestState() {
    List<Fund> allFunds = fundRepository.findAll();
    List<SubFund> subFundsToSave = new ArrayList<>();

    allFunds.forEach(fund -> {
      Date constitutionDate = fund.getConstitutionDate();
      List<SubFund> subFunds = fund.getSubFunds();
      addMissingSubFunds(subFunds, constitutionDate, fund.getPreLiquidationOpeningDate(), fund.isAutoUpdateSubFunds());
      List<SubFundDto> subFundDtos = subFunds.stream().map(subFundMapper::subFundToSubFundDto).toList();
      if (!subFundDtos.isEmpty()) {
        getLatestSubFundsStateByFund(subFundDtos, fund.getId(), new Date());
        List<SubFund> updatedSubFunds = subFundDtos.stream().map(subFundMapper::subFundDtoToSubFund).toList();
        updatedSubFunds.forEach(subFund -> subFund.setFund(fund));
        subFundsToSave.addAll(updatedSubFunds);
      }


    });
    subFundRepository.saveAll(subFundsToSave);
  }

  @Override
  public void addMissingSubFunds(List<SubFund> subFunds, Date constitutionDate, Date preLiquidationOpeningDate,
      boolean isAutoUpdateSubFunds) {
    if (isAutoUpdateSubFunds) {
      if (constitutionDate != null) {
        int creationYear = constitutionDate.toInstant()
            .atZone(ZoneId.systemDefault())
            .getYear();
        int actualYear = LocalDate.now().getYear();
        int preLiquidationOpeningYear = getpreLiquidationOpeningYear(preLiquidationOpeningDate);
        int finalYear = min(actualYear, preLiquidationOpeningYear);
        Set<Integer> alreadyExistingSubFunds = subFunds.stream().map(SubFund::getReleaseYear).collect(Collectors.toSet());
        HashMap<Integer, SubFund> desactivatedSubFunds = new HashMap<>();
        subFunds.forEach(subFund -> {
          if (!subFund.isActive()) {
            desactivatedSubFunds.put(subFund.getReleaseYear(), subFund);
          }
        });
        for (int year = creationYear; year <= finalYear; year++) {
          if (!alreadyExistingSubFunds.contains(year)) {
            SubFund subFund = new SubFund();
            subFund.setReleaseYear(year);
            int usageEndYear = year + 2;
            int repaymentStartYear = year + 6;
            LocalDate usageEndLocalDate = LocalDate.of(usageEndYear, 12, 31);
            Date usageEndDate = Date.from(
                usageEndLocalDate.atStartOfDay(ZoneId.systemDefault()).toInstant()
            );
            LocalDate repaymentStartLocalDate = LocalDate.of(repaymentStartYear, 1, 1);
            Date repaymentStartDate = Date.from(
                repaymentStartLocalDate.atStartOfDay(ZoneId.systemDefault()).toInstant()
            );
            subFund.setUsageEndDate(usageEndDate);
            subFund.setRepaymentStartDate(repaymentStartDate);

            subFunds.add(subFund);
          } else if (desactivatedSubFunds.containsKey(year)) {
            SubFund desactivatedSubFund = desactivatedSubFunds.get(year);
            desactivatedSubFund.setActive(true);

          }
        }
      }
    }

  }

  @Override
  public void removeSubFundsBeforeConstitutionDate(List<SubFund> subFunds, Date constitutionDate, boolean isAutoUpdateSubFunds) {
    if (isAutoUpdateSubFunds) {
      int creationYear;
      if (constitutionDate != null) {
        creationYear = constitutionDate.toInstant()
            .atZone(ZoneId.systemDefault())
            .getYear();
      } else {
        creationYear = LocalDate.now().getYear() + 1;
      }
      if (subFunds != null) {
        subFunds.forEach(subFund -> {
          if (subFund.getReleaseYear() < creationYear) {
            subFund.setActive(false);
          }
        });
      }
    }

  }

  @Override
  public void removeSubFundsAfterPreLiquidationOpeningDate(List<SubFund> subFunds, Date preLiquidationOpeningDate,
      boolean isAutoUpdateSubFunds) {
    if (isAutoUpdateSubFunds) {
      int preLiquidationOpeningYear = getpreLiquidationOpeningYear(preLiquidationOpeningDate);
      if (subFunds != null) {
        subFunds.forEach(subFund -> {
          if (subFund.getReleaseYear() > preLiquidationOpeningYear) {
            subFund.setActive(false);
          }
        });
      }
    }

  }

  @Override
  public ResultListWrapper<SubFundDto> getSubFundsPageByFund(Long fundId, int page, int itemPerPage,
      SpecificationConfig specificationConfig, Date date) {

    Specification<SubFund> spec;
    if (fundId != null) {
      spec = Specification.where(SubFundSpecification.hasFundId(fundId));
    } else {
      spec = Specification.where(null);
    }
    specificationConfig.setSearchFields(Arrays.asList("releaseYear", "usageEndDate", "repaymentStartDate"));
    Specification<SubFund> specification = Specification.where(
        new EntitySpecification<>(specificationConfig));
    spec = spec.and(specification);
    spec = spec.and(SubFundSpecification.isActiveTrue());
    spec = spec.and(accessRightsSpecificationService.getSubFundSpecification());

    List<SubFund> subFunds = subFundRepository.findAll(spec, PageRequest.of(page - 1, itemPerPage)).getContent();
    List<SubFundDto> subFundDtos = subFunds.stream().map(subFundMapper::subFundToSubFundDto).toList();
    getLatestSubFundsStateByFund(subFundDtos, fundId, date);
    Long count = subFundRepository.count(spec);
    return new ResultListWrapper<>(count, subFundDtos);


  }

  @Override
  public ResultListWrapper<SubFundDto> getSubFundsPage(int page, int itemPerPage, SpecificationConfig specificationConfig, Date date
          , boolean applyAccessRights,long ruleId) {

    List<SubFundDto> subFundDtos;
    Long count;

    if (ruleId == -1)
    {
      Specification<SubFund> spec = SubFundSpecification.isActiveTrue();

      specificationConfig.setSearchFields(Arrays.asList("fund.name", "releaseYear", "usageEndDate", "repaymentStartDate"));
      Specification<SubFund> specification = Specification.where(
              new EntitySpecification<>(specificationConfig));
      spec = spec.and(specification);
      spec = spec.and(accessRightsSpecificationService.getSubFundSpecification());

      List<SubFund> subFunds = subFundRepository.findAll(spec, PageRequest.of(page - 1, itemPerPage)).getContent();
      subFundDtos = subFunds.stream().map(subFundMapper::subFundToSubFundDto).toList();
      getLatestSubFundsStateForAllFunds(subFundDtos, date);

       count = subFundRepository.count(spec);

    }
    else
    {
      ResultListWrapper<SubFund> subFundResult = ruleService.applyRulePageByIdWithConvertion(ruleId,
              PageRequest.of(page - 1, itemPerPage), applyAccessRights);
      subFundDtos=subFundResult.getResults().stream().map(subFundMapper::subFundToSubFundDto).toList();
      count=subFundResult.getCount();

    }

    return new ResultListWrapper<>(count, subFundDtos);


  }

  @Override
  public List<SubFundDto> getSubFundsListByFundId(Long fundId) {
    List<SubFund> subFunds = subFundRepository.findByFund_IdAndActiveTrueOrderByReleaseYearAsc(fundId);
    return subFunds.stream().map(subFundMapper::subFundToSubFundDto).toList();
  }

  @Override
  public List<SubFundDto> getAllSubFundsList() {
    List<SubFund> subFunds = subFundRepository.findByActiveTrueOrderByFund_NameAscReleaseYearAsc();
    return subFunds.stream().map(subFundMapper::subFundToSubFundDto).toList();
  }

  public void calculateReleasedAmountsByYear(Map<Integer, Double> releasedAmountsMap, List<CapitalCallAndDist> capitalCallList) {
    capitalCallList.forEach(capitalCall -> {

      Integer year = capitalCall.getDate().toInstant()
          .atZone(ZoneId.systemDefault())
          .getYear();
      if (!releasedAmountsMap.containsKey(year)) {
        releasedAmountsMap.put(year, 0.0);
      }
      releasedAmountsMap.put(year, releasedAmountsMap.get(year) + capitalCall.getAmount());

    });
  }

  public void calculateReimbursedAmountsBySubFund(Map<Long, Double> reimbursedAmountsMap, List<CapitalCallAndDist> distributions) {
    distributions.forEach(distrubtion -> {
      if (distrubtion.getSubFund() != null && distrubtion.getSubFund().getId() != null) {
        Long key = distrubtion.getSubFund().getId();
        if (!reimbursedAmountsMap.containsKey(key)) {
          reimbursedAmountsMap.put(key, 0.0);
        }
        reimbursedAmountsMap.put(key, reimbursedAmountsMap.get(key) + distrubtion.getAmount());

      }
    });
  }

  private void calculateEffectiveEmploymentAmountsBySubFund(HashMap<Long, BigDecimal> regulatoryEffectiveEmploymentAmountMap,
      HashMap<Long, BigDecimal> fiscalEffectiveEmploymentAmountMap,
      HashMap<Long, BigDecimal> offCatalogEffectiveEmploymentAmountMap,
      HashMap<Long, BigDecimal> freeEffectiveEmploymentAmountMap,
      HashMap<Long, BigDecimal> ocaEffectiveEmploymentAmountMap,
      HashMap<Long, BigDecimal> ocaCatalogEffectiveEmploymentAmountMap,
      List<FundCashflow> cashflowList, CashflowTypeEnum cashflowTypeEnum) {
    cashflowList.forEach(cashflow -> {
      if (cashflow.getSubFund() != null && cashflow.getSubFund().getId() != null) {

        Long key = cashflow.getSubFund().getId();
        InvestmentScopeEnum investmentScope = cashflow.getInvestmentScope();
        InstrumentTypeEnum instrumentType = null;
        if (cashflow.getInstrument() != null) {
          instrumentType = cashflow.getInstrument().getInstrumentType();
        }
        double cashflowAmount = getCashflowAmount(cashflow);
        if (cashflowTypeEnum.equals(CashflowTypeEnum.DIVESTMENT)) {
          cashflowAmount = cashflowAmount * -1;
        }

        if (Math.abs(cashflowAmount) > EPSILON) {
          if (InvestmentScopeEnum.CATALOGUE.equals(investmentScope)) {
            incrementEffectiveEmploymentAmount(regulatoryEffectiveEmploymentAmountMap, key, cashflowAmount);
            incrementEffectiveEmploymentAmount(fiscalEffectiveEmploymentAmountMap, key, cashflowAmount);

            if (InstrumentTypeEnum.OBLIGATION.equals(instrumentType)) {
              incrementEffectiveEmploymentAmount(ocaCatalogEffectiveEmploymentAmountMap, key, cashflowAmount);
            }
          } else if (InvestmentScopeEnum.HORS_CATALOGUE.equals(investmentScope)) {
            incrementEffectiveEmploymentAmount(regulatoryEffectiveEmploymentAmountMap, key, cashflowAmount);
            incrementEffectiveEmploymentAmount(offCatalogEffectiveEmploymentAmountMap, key, cashflowAmount);

          } else if (InvestmentScopeEnum.LIBRE.equals(investmentScope)) {
            incrementEffectiveEmploymentAmount(freeEffectiveEmploymentAmountMap, key, cashflowAmount);
          }

          if (InstrumentTypeEnum.OBLIGATION.equals(instrumentType)) {
            incrementEffectiveEmploymentAmount(ocaEffectiveEmploymentAmountMap, key, cashflowAmount);
          }
        }
      }
    });

  }

  @Override
  public void getLatestSubFundsStateForAllFunds(List<SubFundDto> subFundDtoList, Date date) {
    Map<Long, List<SubFundDto>> subFundsByFundId = new HashMap<>();
    if (subFundDtoList != null) {
      subFundDtoList.forEach(subFundDto -> {

        if (!subFundsByFundId.containsKey(subFundDto.getFund().getId())) {
          subFundsByFundId.put(subFundDto.getFund().getId(), new ArrayList<>());
        }
        subFundsByFundId.get(subFundDto.getFund().getId()).add(subFundDto);

      });
      subFundsByFundId.forEach((fundId, subFundList) -> getLatestSubFundsStateByFund(subFundList, fundId, date));
    }

  }

  public void getLatestSubFundsStateByFund(List<SubFundDto> subFundDtoList, Long fundId, Date date) {
    List<CapitalCallAndDist> capitalCallList =
        capitalCallRepo.findByFundIdAndTypeCashflow_TypeAndDateLessThanEqualOrderByDateAsc(fundId, InvestorCashflowTypeEnum.CAPITAL_CALL,
            date);
    List<CapitalCallAndDist> distrubtionList =
        capitalCallRepo.findByFundIdAndTypeCashflow_TypeAndDateLessThanEqualOrderByDateAsc(fundId, InvestorCashflowTypeEnum.DISTRIBUTION,
            date);
    List<CapitalCallAndDist> distrubtionOfCurrentProceedsList =
            capitalCallRepo.findByFundIdAndTypeCashflow_TypeAndDateLessThanEqualOrderByDateAsc(fundId, InvestorCashflowTypeEnum.DISTRIBUTION_OF_CURRENT_PROCEEDS,
                    date);
    List<CapitalCallAndDist> distributions =
            Stream.concat(
                            distrubtionList.stream(),
                            distrubtionOfCurrentProceedsList.stream()
                    )
                    .toList();

    HashMap<Integer, Double> releasedAmountsMap = new HashMap<>();
    calculateReleasedAmountsByYear(releasedAmountsMap, capitalCallList);
    HashMap<Long, Double> reimbursedAmountsMap = new HashMap<>();
    calculateReimbursedAmountsBySubFund(reimbursedAmountsMap, distributions);

    String regulatoryMinEmploymentRatio = null;
    String fiscalMinEmploymentRatio = null;
    String offCatalogMaxEmploymentRatio = null;
    String freeMaxEmploymentRatio = null;
    String ocaMaxEmploymentRatio = null;
    String ocaCatalogMaxEmploymentRatio = null;

    BigDecimal regulatoryMinEmploymentRatioValue = null;
    BigDecimal fiscalMinEmploymentRatioValue = null;
    BigDecimal offCatalogMaxEmploymentRatioValue = null;
    BigDecimal freeMaxEmploymentRatioValue = null;
    BigDecimal ocaMaxEmploymentRatioValue = null;
    BigDecimal ocaCatalogMaxEmploymentRatioValue = null;

    Optional<Fund> fundOptional = fundRepository.findById(fundId);
    if (fundOptional.isPresent()) {
      Fund fund = fundOptional.get();
      if (fund.getEmploymentRatio() != null) {
        regulatoryMinEmploymentRatio = fund.getEmploymentRatio().getValue();
        regulatoryMinEmploymentRatioValue = parsePercentageToRatio(regulatoryMinEmploymentRatio);
      }
      if (fund.getTaxRatio() != null) {
        fiscalMinEmploymentRatio = fund.getTaxRatio().getValue();
        fiscalMinEmploymentRatioValue = parsePercentageToRatio(fiscalMinEmploymentRatio);
      }
      if (fund.getOffCatalogMaxEmploymentRatioParam() != null) {
        offCatalogMaxEmploymentRatio = fund.getOffCatalogMaxEmploymentRatioParam().getValue();
        offCatalogMaxEmploymentRatioValue = parsePercentageToRatio(offCatalogMaxEmploymentRatio);
      }
      if (fund.getFreeMaxEmploymentRatioParam() != null) {
        freeMaxEmploymentRatio = fund.getFreeMaxEmploymentRatioParam().getValue();
        freeMaxEmploymentRatioValue = parsePercentageToRatio(freeMaxEmploymentRatio);
      }
      if (fund.getOcaMaxEmploymentRatioParam() != null) {
        ocaMaxEmploymentRatio = fund.getOcaMaxEmploymentRatioParam().getValue();
        ocaMaxEmploymentRatioValue = parsePercentageToRatio(ocaMaxEmploymentRatio);
      }
      if (fund.getOcaCatalogMaxEmploymentRatioParam() != null) {
        ocaCatalogMaxEmploymentRatio = fund.getOcaCatalogMaxEmploymentRatioParam().getValue();
        ocaCatalogMaxEmploymentRatioValue = parsePercentageToRatio(ocaCatalogMaxEmploymentRatio);
      }


    }

    List<FundCashflow> investmentCashflowList =
        fundCashflowRepository.findByFundIdAndTransactionNature_TypeAndTransactionNature_SignAndDateLessThanEqualOrderByDateAsc
            (fundId, CashflowTypeEnum.INVESTMENT, -1L, date);
    List<FundCashflow> divestmentCashflowList =
        fundCashflowRepository.findByFundIdAndTransactionNature_TypeAndTransactionNature_SignAndDateLessThanEqualOrderByDateAsc
            (fundId, CashflowTypeEnum.DIVESTMENT, 1L, date);
    HashMap<Long, BigDecimal> regulatoryEffectiveEmploymentAmountMap = new HashMap<>();
    HashMap<Long, BigDecimal> fiscalEffectiveEmploymentAmountMap = new HashMap<>();
    HashMap<Long, BigDecimal> offCatalogEffectiveEmploymentAmountMap = new HashMap<>();
    HashMap<Long, BigDecimal> freeEffectiveEmploymentAmountMap = new HashMap<>();
    HashMap<Long, BigDecimal> ocaEffectiveEmploymentAmountMap = new HashMap<>();
    HashMap<Long, BigDecimal> ocaCatalogEffectiveEmploymentAmountMap = new HashMap<>();

    calculateEffectiveEmploymentAmountsBySubFund(regulatoryEffectiveEmploymentAmountMap, fiscalEffectiveEmploymentAmountMap,
        offCatalogEffectiveEmploymentAmountMap, freeEffectiveEmploymentAmountMap, ocaEffectiveEmploymentAmountMap,
        ocaCatalogEffectiveEmploymentAmountMap, investmentCashflowList, CashflowTypeEnum.INVESTMENT);

    calculateEffectiveEmploymentAmountsBySubFund(regulatoryEffectiveEmploymentAmountMap, fiscalEffectiveEmploymentAmountMap,
        offCatalogEffectiveEmploymentAmountMap, freeEffectiveEmploymentAmountMap, ocaEffectiveEmploymentAmountMap,
        ocaCatalogEffectiveEmploymentAmountMap, divestmentCashflowList, CashflowTypeEnum.DIVESTMENT);

    for (SubFundDto subFundDto : subFundDtoList) {

      subFundDto.setReimbursedAmount(reimbursedAmountsMap.getOrDefault(subFundDto.getId(), 0.0));
      subFundDto.setReleasedAmount(releasedAmountsMap.getOrDefault(subFundDto.getReleaseYear(), 0.0));

      subFundDto.setFiscalMinEmploymentRatio(fiscalMinEmploymentRatio);
      subFundDto.setRegulatoryMinEmploymentRatio(regulatoryMinEmploymentRatio);
      subFundDto.setOffCatalogMaxEmploymentRatio(offCatalogMaxEmploymentRatio);
      subFundDto.setFreeMaxEmploymentRatio(freeMaxEmploymentRatio);
      subFundDto.setOcaMaxEmploymentRatio(ocaMaxEmploymentRatio);
      subFundDto.setOcaCatalogMaxEmploymentRatio(ocaCatalogMaxEmploymentRatio);

      if (regulatoryMinEmploymentRatioValue == null) {
        subFundDto.setRegulatoryMinEmploymentAmount(null);
      } else {
        subFundDto.setRegulatoryMinEmploymentAmount(
            regulatoryMinEmploymentRatioValue.multiply(BigDecimal.valueOf(subFundDto.getReleasedAmount())));
      }
      if (fiscalMinEmploymentRatioValue == null) {
        subFundDto.setFiscalMinEmploymentAmount(null);
      } else {
        subFundDto.setFiscalMinEmploymentAmount(fiscalMinEmploymentRatioValue.multiply(BigDecimal.valueOf(subFundDto.getReleasedAmount())));
      }
      if (offCatalogMaxEmploymentRatioValue == null) {
        subFundDto.setOffCatalogMaxEmploymentAmount(null);
      } else {
        subFundDto.setOffCatalogMaxEmploymentAmount(offCatalogMaxEmploymentRatioValue.multiply(BigDecimal.valueOf(subFundDto.getReleasedAmount())));
      }
      if (freeMaxEmploymentRatioValue == null) {
        subFundDto.setFreeMaxEmploymentAmount(null);
      } else {
        subFundDto.setFreeMaxEmploymentAmount(freeMaxEmploymentRatioValue.multiply(BigDecimal.valueOf(subFundDto.getReleasedAmount())));
      }

      if (ocaMaxEmploymentRatioValue == null) {
        subFundDto.setOcaMaxEmploymentAmount(null);
      } else {
        subFundDto.setOcaMaxEmploymentAmount(
                ocaMaxEmploymentRatioValue.multiply(BigDecimal.valueOf(subFundDto.getReleasedAmount())));
      }
      if (ocaCatalogMaxEmploymentRatioValue == null) {
        subFundDto.setOcaCatalogMaxEmploymentAmount(null);
      } else {
        subFundDto.setOcaCatalogMaxEmploymentAmount(ocaCatalogMaxEmploymentRatioValue.multiply(BigDecimal.valueOf(subFundDto.getReleasedAmount())));
      }

      subFundDto.setRegulatoryEffectiveEmploymentAmount(
          regulatoryEffectiveEmploymentAmountMap.getOrDefault(subFundDto.getId(), BigDecimal.ZERO));
      subFundDto.setFiscalEffectiveEmploymentAmount(fiscalEffectiveEmploymentAmountMap.getOrDefault(subFundDto.getId(), BigDecimal.ZERO));
      subFundDto.setOffCatalogEffectiveEmploymentAmount(
          offCatalogEffectiveEmploymentAmountMap.getOrDefault(subFundDto.getId(), BigDecimal.ZERO));
      subFundDto.setFreeEffectiveEmploymentAmount(freeEffectiveEmploymentAmountMap.getOrDefault(subFundDto.getId(), BigDecimal.ZERO));
      subFundDto.setOcaEffectiveEmploymentAmount(ocaEffectiveEmploymentAmountMap.getOrDefault(subFundDto.getId(), BigDecimal.ZERO));
      subFundDto.setOcaCatalogEffectiveEmploymentAmount(
          ocaCatalogEffectiveEmploymentAmountMap.getOrDefault(subFundDto.getId(), BigDecimal.ZERO));

      subFundDto.setRegulatoryEffectiveEmploymentRatio(
          safeRatio(subFundDto.getRegulatoryEffectiveEmploymentAmount(), subFundDto.getReleasedAmount()));
      subFundDto.setFiscalEffectiveEmploymentRatio(
          safeRatio(subFundDto.getFiscalEffectiveEmploymentAmount(), subFundDto.getReleasedAmount()));
      subFundDto.setOffCatalogEffectiveEmploymentRatio(
          safeRatio(subFundDto.getOffCatalogEffectiveEmploymentAmount(), subFundDto.getReleasedAmount()));
      subFundDto.setFreeEffectiveEmploymentRatio(safeRatio(subFundDto.getFreeEffectiveEmploymentAmount(), subFundDto.getReleasedAmount()));
      subFundDto.setOcaEffectiveEmploymentRatio(safeRatio(subFundDto.getOcaEffectiveEmploymentAmount(), subFundDto.getReleasedAmount()));
      subFundDto.setOcaCatalogEffectiveEmploymentRatio(
          safeRatio(subFundDto.getOcaCatalogEffectiveEmploymentAmount(), subFundDto.getReleasedAmount()));

      if (subFundDto.getRegulatoryMinEmploymentAmount() != null) {
        subFundDto.setRegulatoryRemainingToInvestAmount(
            subFundDto.getRegulatoryMinEmploymentAmount().subtract(subFundDto.getRegulatoryEffectiveEmploymentAmount()));
      }
      if (subFundDto.getFiscalMinEmploymentAmount() != null) {
        subFundDto.setFiscalRemainingToInvestAmount(
            subFundDto.getFiscalMinEmploymentAmount().subtract(subFundDto.getFiscalEffectiveEmploymentAmount()));

      }
      if (subFundDto.getOffCatalogMaxEmploymentAmount() != null) {
        subFundDto.setOffCatalogRemainingAvailableAmount(
                subFundDto.getOffCatalogMaxEmploymentAmount().subtract(subFundDto.getOffCatalogEffectiveEmploymentAmount()));

      }
      if (subFundDto.getFreeMaxEmploymentAmount() != null) {
        subFundDto.setFreeRemainingAvailableAmount(
                subFundDto.getFreeMaxEmploymentAmount().subtract(subFundDto.getFreeEffectiveEmploymentAmount()));

      }
      if (subFundDto.getOcaMaxEmploymentAmount() != null) {
        subFundDto.setOcaRemainingAvailableAmount(
                subFundDto.getOcaMaxEmploymentAmount().subtract(subFundDto.getOcaEffectiveEmploymentAmount()));

      }
      if (subFundDto.getOcaCatalogMaxEmploymentAmount() != null) {
        subFundDto.setOcaCatalogRemainingAvailableAmount(
                subFundDto.getOcaCatalogMaxEmploymentAmount().subtract(subFundDto.getOcaCatalogEffectiveEmploymentAmount()));

      }






    }
  }

}
