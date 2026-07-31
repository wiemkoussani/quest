package com.africinvest.erp.service.impl.loan;

import com.africinvest.erp.converters.mappers.LoanMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.loan.LoanPortion;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Forex;
import com.africinvest.erp.domain.parameter.Rates;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.dto.loan.LoanPortionDto;
import com.africinvest.erp.dto.loan.LoanSimulationVariationDto;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.enumerations.LoanType;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.erp.repository.parameter.CurrencyRepository;
import com.africinvest.erp.repository.parameter.ForexRepository;
import com.africinvest.erp.repository.receivable.ReceivableRepository;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.loan.IBulletLoansSimulationService;
import com.africinvest.erp.service.loan.ILoansSimulationService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoansSimulationServiceImpl implements ILoansSimulationService {


  private final LoanUtilsService loanUtilsService;

  private final LoanRepository loanRepository;

  private final LoanMapper loanMapper;

  private final ForexRepository forexRepository;

  private final CurrencyRepository currencyRepository;

  private final FundRepository fundRepository;

  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final ReceivableRepository receivableRepository;
  private final IBulletLoansSimulationService bulletLoansSimulationService;


  @Override
  public List<LoanPortionDto> simulateLoan(LoanSimulationVariationDto simulationDto) {
    return (simulationDto.getLoan().getType().equals(LoanType.BULLET))
        ? bulletLoansSimulationService.simulateCapitalizedInterestLoan(simulationDto)
        : this.simulateLinearOrConstantLoan(simulationDto);
  }

  private List<LoanPortionDto> simulateLinearOrConstantLoan(
      LoanSimulationVariationDto simulationDto) {
    List<LoanPortionDto> portions = new ArrayList<>();

    this.addPreviousPortionsUpToModificationIndex(simulationDto, portions);

    this.handleModifiedPortion(simulationDto, portions);

    this.handleSubsequentPortions(simulationDto, portions);

    return portions;
  }


  @Override
  public List<LoanPortionDto> getLoanSimulation(LoanDto loanDto) {
    List<LoanPortionDto> portions = new ArrayList<>();
    if (loanDto.getId() != null) {
      Loan loan = loanRepository.findById(loanDto.getId()).orElse(null);
      if (!loan.getPortions().isEmpty() && !loanUtilsService.loanHasChanged(loan, loanDto)) {
        loan.getPortions().sort(Comparator.comparing(LoanPortion::getRepaymentDate));
        for (LoanPortion portion : loan.getPortions()) {
          LoanPortionDto dto = loanMapper.loanPortionToLoanPortionDto(portion);
          setPermissionLevels(dto);
          portions.add(dto);
        }
      } else {
        portions =
            (loanDto.getType().equals(LoanType.BULLET)) ? bulletLoansSimulationService.simulateLoanWithCapitalizedInterests(
                loanDto)
                : (loanDto.getType().equals(LoanType.LINEAR)) ? this.simulateLinearLoan(loanDto)
                    : this.simulateConstantLoan(loanDto);
      }
    } else {
      portions =
          (loanDto.getType().equals(LoanType.BULLET)) ? bulletLoansSimulationService.simulateLoanWithCapitalizedInterests(
              loanDto)
              : (loanDto.getType().equals(LoanType.LINEAR)) ? this.simulateLinearLoan(loanDto)
                  : this.simulateConstantLoan(loanDto);
    }
    return portions;
  }

  private void setPermissionLevels(LoanPortionDto loanPortionDto) {
    ReceivableDto receivableDto = loanPortionDto.getReceivableDto();
    Receivable receivable = receivableRepository.findReceivableById(receivableDto.getId());
    Set<OwnedEntityDealOrFundRelated> ownedEntity = new HashSet<>();
    ownedEntity.add(receivable);
    Fund fund;
    //TO BE CHANGED: START
    if (receivable.isPayable()) {
      fund = fundRepository.findById(receivable.getPayer().getId()).orElse(null);
    } else {
      fund = fundRepository.findById(receivable.getBeneficiary().getId()).orElse(null);
    }
    //TO BE CHANGED: END

    receivable.setFund(fund);
    Map<Long, Long> receivablePrivilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        AccessRightsStaticSectionEnum.PIPELINE_ALERTS, AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT);

    if (receivable.isPayable()) {
      Map<Long, Long> capitalCallAndDistPrivilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
          null, AccessRightsStaticSectionEnum.FUND_INVESTORS);
      Long capitalCallPermissionLevel = capitalCallAndDistPrivilegeMap.getOrDefault(receivable.getId(), PrivilegeLevelsConstants.NO_ACCESS);
      receivableDto.setCapitalCallAndDistPermissionLevel(capitalCallPermissionLevel);
    } else {
      Map<Long, Long> cashflowPrivilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
          AccessRightsStaticSectionEnum.PIPELINE_INVESTMENT_CASHFLOW, null);
      Long cashflowPermissionLevel = cashflowPrivilegeMap.getOrDefault(receivable.getId(), PrivilegeLevelsConstants.NO_ACCESS);
      receivableDto.setCashflowPermissionLevel(cashflowPermissionLevel);
    }
    Long receivablePermissionLevel = receivablePrivilegeMap.getOrDefault(receivable.getId(), PrivilegeLevelsConstants.NO_ACCESS);
    loanPortionDto.getReceivableDto().setPermissionLevel(receivablePermissionLevel);
  }

  @Override
  public List<LoanPortionDto> convertLoanPortionsValues(List<LoanPortionDto> portions, Long loanCurrencyId, Long fundId, String currency) {
    List<Forex> forexRates = forexRepository.findByActiveTrueOrderBySortRankAsc();

    Currency fundCurrency = this.getRelatedFundCurrency(fundId);
    Currency loanCurrency = this.getRelatedLoanCurrency(loanCurrencyId);
    if (fundCurrency != null && loanCurrency != null) {
      if ("lcy".equals(currency)) {
        convertPortionsValueFromFCYToLCY(portions, forexRates, fundCurrency, loanCurrency);
      } else {
        convertPortionsValueFromLCYToFCY(portions, forexRates, fundCurrency, loanCurrency);
      }
    }
    return portions;
  }

  private void convertPortionsValueFromFCYToLCY(List<LoanPortionDto> portions, List<Forex> forexRates, Currency fundCurrency,
      Currency loanCurrency) {
    convertPortionsValues(portions, forexRates, fundCurrency, loanCurrency, true);
  }

  private void convertPortionsValueFromLCYToFCY(List<LoanPortionDto> portions, List<Forex> forexRates, Currency fundCurrency,
      Currency loanCurrency) {
    convertPortionsValues(portions, forexRates, fundCurrency, loanCurrency, false);
  }

  private void convertPortionsValues(List<LoanPortionDto> portions, List<Forex> forexRates, Currency fundCurrency, Currency loanCurrency,
      boolean fcyToLcy) {
    for (LoanPortionDto portion : portions) {
      Forex closestForex = getClosestForexToPortionPaymentDate(portion.getRepaymentDate(), forexRates);
      double conversionRate = determineConversionRate(closestForex, fundCurrency, loanCurrency, fcyToLcy);
      convertPortionValues(portion, conversionRate);
    }
  }

  private double determineConversionRate(Forex closestForex, Currency fundCurrency, Currency loanCurrency, boolean fcyToLcy) {
    Double fundToLoanRate = findMatchingRate(closestForex, fundCurrency, loanCurrency);
    Double loanToFundRate = findMatchingRate(closestForex, loanCurrency, fundCurrency);

    if (fcyToLcy) {
      return (fundToLoanRate != null && fundToLoanRate != 0) ? 1 / fundToLoanRate : (loanToFundRate != null) ? loanToFundRate : 0;
    } else {
      return (fundToLoanRate != null) ? fundToLoanRate : (loanToFundRate != null && loanToFundRate != 0) ? 1 / loanToFundRate : 0;
    }

  }

  private Double findMatchingRate(Forex forex, Currency baseCurrency, Currency targetCurrency) {
    if (forex != null && baseCurrency != null && targetCurrency != null) {
      Rates matchingRateWithTargetCurrency = forex.getRates().stream().filter(rate -> rate.getCurrency().equals(targetCurrency)).findFirst()
          .orElse(null);
      Rates matchingRateWithBaseCurrency = forex.getRates().stream().filter(rate -> rate.getCurrency().equals(baseCurrency)).findFirst()
          .orElse(null);
      if (matchingRateWithBaseCurrency != null && matchingRateWithTargetCurrency != null && matchingRateWithTargetCurrency.getRate() != 0) {
        return matchingRateWithBaseCurrency.getRate() / matchingRateWithTargetCurrency.getRate();
      }
    }
    return null;
  }

  private Currency getRelatedLoanCurrency(Long loanCurrencyId) {
    return currencyRepository.findById(loanCurrencyId).orElse(null);
  }

  private Currency getRelatedFundCurrency(Long fundId) {
    Fund relatedFund = fundRepository.findById(fundId).orElse(null);
    if (relatedFund == null) {
      return null;
    }
    return relatedFund.getCurrency();
  }

  private Forex getClosestForexToPortionPaymentDate(Date portionPaymentDate, List<Forex> forexRates) {
    Forex closestForex = null;
    long minDifference = Long.MAX_VALUE;
    for (Forex forex : forexRates) {
      Date forexDate = forex.getDate();
      if (forexDate != null && !forexDate.after(portionPaymentDate)) {
        long difference = portionPaymentDate.getTime() - forex.getDate().getTime();
        if (difference < minDifference) {
          minDifference = difference;
          closestForex = forex;
        }
      }
    }

    return closestForex;
  }

  private void convertPortionValues(LoanPortionDto portion, double conversionRate) {
    portion.setPrincipal(portion.getPrincipal() * conversionRate);
    portion.setRestCapital(portion.getRestCapital() * conversionRate);
    portion.setInterests(portion.getInterests() * conversionRate);
    portion.setInterestsCapitalization(portion.getInterestsCapitalization() * conversionRate);
    portion.setTotalRepayment(portion.getTotalRepayment() * conversionRate);
  }


  public List<LoanPortionDto> simulateConstantLoan(LoanDto loanDto) {
    LoanPortionDto previousPortion;
    Calendar calendar = Calendar.getInstance();
    int nbOfPortions = this.calculateNumberOfPortions(loanDto);
    int nbrOfGracePortions = this.calculateNumberOfGracePortions(loanDto);

    List<LoanPortionDto> portions = new ArrayList<>(nbOfPortions);

    for (int i = 0; i < nbOfPortions; i++) {
      LoanPortionDto portionDto = new LoanPortionDto();
      previousPortion = this.getPreviousPortion(i, portions);

      portionDto.setRepaymentDate(this.calculateRepaymentDate(calendar, loanDto, previousPortion, i));
      calendar.setTime(portionDto.getRepaymentDate());
      portionDto.setInterestRate(loanDto.getRatePercentage());
      portionDto.setPeriodCoeff(this.calculatePeriodCoeff(loanDto, portionDto, calendar, i, previousPortion));

      double initialCapital = this.getInitialCapital(i, loanDto, previousPortion);
      this.calculateConstantLoanDetails(portionDto, i, loanDto, initialCapital, nbrOfGracePortions, previousPortion);

      portions.add(portionDto);
    }

    return portions;
  }

  private void calculateConstantLoanDetails(LoanPortionDto portionDto, int indexOfCurrentPortion, LoanDto loanDto, double initialCapital,
      int nbrOfGracePortions, LoanPortionDto previousPortion) {

    if (loanDto.isInterestCapitalization() && loanDto.getGracePeriod() > 0) {
      if (indexOfCurrentPortion < nbrOfGracePortions) {
        this.calculateConstantLoanGracePeriodValues(portionDto, loanDto, previousPortion, indexOfCurrentPortion);
      } else {
        this.calculateConstantLoanPortionsValuesAfterGracePeriod(portionDto, indexOfCurrentPortion, nbrOfGracePortions, loanDto,
            previousPortion);
      }
    } else {
      this.calculateConstantLoanPortionValuesWithoutGracePeriod(portionDto, indexOfCurrentPortion, loanDto, initialCapital,
          nbrOfGracePortions);

    }
  }

  private void calculateConstantLoanPortionValuesWithoutGracePeriod(LoanPortionDto portionDto, int indexOfCurrentPortion, LoanDto loanDto,
      double initialCapital, int nbrOfGracePortions) {
    if (indexOfCurrentPortion == 0) {
      portionDto.setRestCapital(loanDto.getAmount());
    } else {
      portionDto.setRestCapital(initialCapital);
    }
    double interests = this.calculateConstantLoanInterests(initialCapital, loanDto, portionDto.getPeriodCoeff());
    double amountToBePaid = this.getPortionTotalRepayment(indexOfCurrentPortion, nbrOfGracePortions, loanDto, interests,
        loanDto.getAmount());
    portionDto.setInterests(interests);
    portionDto.setInterestsCapitalization(0.0);
    portionDto.setTotalInterests(interests);
    portionDto.setTotalRepayment(amountToBePaid);
    portionDto.setPrincipal(amountToBePaid - interests);
  }

  private void calculateConstantLoanPortionsValuesAfterGracePeriod(LoanPortionDto portionDto, int indexOfCurrentPortion,
      int nbrOfGracePortions, LoanDto loanDto, LoanPortionDto previousPortion) {
    portionDto.setRestCapital(
        previousPortion.getRestCapital() - previousPortion.getPrincipal() + previousPortion.getInterestsCapitalization());
    double interests = this.calculateConstantLoanInterests(portionDto.getRestCapital(), loanDto, portionDto.getPeriodCoeff());
    if (indexOfCurrentPortion == nbrOfGracePortions) {
      double amountToBePaid = this.getPortionTotalRepayment(indexOfCurrentPortion, nbrOfGracePortions, loanDto, interests,
          portionDto.getRestCapital());
      portionDto.setTotalRepayment(amountToBePaid);
    } else {
      portionDto.setTotalRepayment(previousPortion.getTotalRepayment());
    }
    portionDto.setInterests(interests);
    portionDto.setInterestsCapitalization(0.0);
    portionDto.setPrincipal(portionDto.getTotalRepayment() - portionDto.getInterests());
  }

  private void calculateConstantLoanGracePeriodValues(LoanPortionDto portionDto, LoanDto loanDto, LoanPortionDto previousPortion,
      int indexOfCurrentPortion) {
    portionDto.setPrincipal(0.0);
    if (indexOfCurrentPortion == 0) {
      portionDto.setRestCapital(loanDto.getAmount());
    } else {
      portionDto.setRestCapital(
          previousPortion.getRestCapital() - previousPortion.getPrincipal() + previousPortion.getInterestsCapitalization());
    }
    double interests = this.calculateConstantLoanInterests(portionDto.getRestCapital(), loanDto, portionDto.getPeriodCoeff());
    portionDto.setInterestsCapitalization(interests);
    portionDto.setInterests(0.0);
    portionDto.setTotalRepayment(0.0);
  }

  private double getInitialCapital(int indexOfCurrentPortion, LoanDto loanDto, LoanPortionDto previousPortion) {
    return (indexOfCurrentPortion == 0) ? loanDto.getAmount()
        : previousPortion.getRestCapital() - previousPortion.getPrincipal();
  }

  private double getPortionTotalRepayment(int indexOfCurrentPortion, int nbrOfGracePortions, LoanDto loanDto, double interests,
      double... amount) {
    if (indexOfCurrentPortion < nbrOfGracePortions) {
      return interests;
    } else {
      if (Arrays.stream(amount).count() > 0) {
        return calculateAmountToBePaid(loanDto, Arrays.stream(amount).findFirst().getAsDouble());
      } else {
        return calculateAmountToBePaid(loanDto, loanDto.getAmount());
      }
    }
  }


  private double calculateConstantLoanInterests(double initialCapital, LoanDto loanDto, Double periodCoeff) {
    if (loanDto.isDatesEffectCalculation()) {
      return (initialCapital * loanDto.getRatePercentage() * 0.01) / (12
          / periodCoeff);
    } else {
      return (initialCapital * loanDto.getRatePercentage() * 0.01) / ((double) 12
          / loanDto.getPeriodicity());
    }
  }

  private Double calculateAmountToBePaid(LoanDto loanDto, double amount) {
    loanDto.setGracePeriod(loanDto.getGracePeriod() != null ? loanDto.getGracePeriod() : 0);

    double monthlyRate = loanDto.getRatePercentage() * 0.01 / ((double) 12 / loanDto.getPeriodicity());
    int nbOfPortionsToBePaid = (loanDto.getDuration() - loanDto.getGracePeriod()) / loanDto.getPeriodicity();

    return (amount * monthlyRate) / (1 - Math.pow(1 + monthlyRate, -nbOfPortionsToBePaid));
  }


  public List<LoanPortionDto> simulateLinearLoan(LoanDto loanDto) {
    this.initializeLoanGracePeriod(loanDto);
    int nbOfPortions = this.calculateNumberOfPortions(loanDto);
    int nbrOfGracePortions = this.calculateNumberOfGracePortions(loanDto);

    List<LoanPortionDto> portions = new ArrayList<>(nbOfPortions);
    Calendar calendar = Calendar.getInstance();
    LoanPortionDto previousPortion;

    for (int i = 0; i < nbOfPortions; i++) {
      LoanPortionDto portionDto = new LoanPortionDto();

      previousPortion = this.getPreviousPortion(i, portions);
      portionDto.setRepaymentDate(this.calculateRepaymentDate(calendar, loanDto, previousPortion, i));
      portionDto.setInterestRate(loanDto.getRatePercentage());
      portionDto.setPeriodCoeff(this.calculatePeriodCoeff(loanDto, portionDto, calendar, i, previousPortion));
      this.calculateLinearLoanDetails(loanDto, portionDto, i, nbOfPortions, nbrOfGracePortions, previousPortion, portions);

      portions.add(portionDto);
    }
    return portions;
  }

  private void initializeLoanGracePeriod(LoanDto loanDto) {
    if (loanDto.getGracePeriod() == null) {
      loanDto.setGracePeriod(0);
    }
  }

  private int calculateNumberOfGracePortions(LoanDto loanDto) {
    if (loanDto.getGracePeriod() != null && loanDto.getGracePeriod() != 0) {
      return (int) Math.round((double) loanDto.getGracePeriod() / loanDto.getPeriodicity());
    }
    return 0;
  }

  private int calculateNumberOfPortions(LoanDto loanDto) {
    return (int) Math.round((double) loanDto.getDuration() / loanDto.getPeriodicity());
  }

  private double calculatePrincipal(LoanDto loanDto) {
    return (loanDto.getAmount() * loanDto.getPeriodicity()) / (loanDto.getDuration() - loanDto.getGracePeriod());
  }

  private Date calculateRepaymentDate(Calendar calendar, LoanDto loanDto, LoanPortionDto previousPortion, int indexOfCurrentPortion) {
    Integer nbrIrregularPortions = (Integer) loanDto.getIrregularLoanPortions().size();
    if (loanDto.isRegularPayment() || !isDividerOfTwelve(loanDto.getPeriodicity())) {
      calendar.setTime((indexOfCurrentPortion == 0) ? loanDto.getFirstPayDate() : previousPortion.getRepaymentDate());
      if (indexOfCurrentPortion != 0) {
        int nbOfDay = calendar.get(Calendar.DAY_OF_MONTH);
        calendar.set(Calendar.MONTH, calendar.get(Calendar.MONTH) + loanDto.getPeriodicity());
        calendar.set(Calendar.DAY_OF_MONTH, nbOfDay);
      }
      return calendar.getTime();
    }
    if (!loanDto.getIrregularLoanPortions().isEmpty()) {
      if (this.isIndexValid(loanDto.getIrregularLoanPortions(), indexOfCurrentPortion)) {
        calendar.setTime(loanDto.getIrregularLoanPortions().get(indexOfCurrentPortion).getRepaymentDate());
      } else {
        int bIndex = (indexOfCurrentPortion - nbrIrregularPortions) % nbrIrregularPortions;
        int yearIncrement = (indexOfCurrentPortion - nbrIrregularPortions) / nbrIrregularPortions + 1;

        Calendar cal = Calendar.getInstance();
        cal.setTime(loanDto.getIrregularLoanPortions().get(bIndex).getRepaymentDate());
        cal.add(Calendar.YEAR, yearIncrement);

        calendar.setTime(cal.getTime());
      }
    }
    return calendar.getTime();
  }

  private boolean isDividerOfTwelve(Integer number) {
    if (number.equals(0)) {
      return false;
    }
    return 12 % number == 0;
  }

  public <T> boolean isIndexValid(List<T> array, int index) {
    return index >= 0 && index < array.size();
  }

  private Double calculatePeriodCoeff(LoanDto loanDto, LoanPortionDto portionDto, Calendar calendar, int indexOfCurrentPortion,
      LoanPortionDto previousPortion) {
    Date previousPortionDate;
    if (indexOfCurrentPortion == 0) {
      previousPortionDate = loanDto.getSignatureDate();
    } else {
      previousPortionDate = previousPortion.getRepaymentDate();
    }

    calendar.setTime(portionDto.getRepaymentDate());
    Calendar signCalendar = Calendar.getInstance();
    signCalendar.setTime(previousPortionDate);
    if (calendar.get(Calendar.DAY_OF_MONTH) == signCalendar.get(Calendar.DAY_OF_MONTH)) {
      int yearDifference = calendar.get(Calendar.YEAR) - signCalendar.get(Calendar.YEAR);
      return (double) ((yearDifference * 12 + calendar.get(Calendar.MONTH)) - signCalendar.get(
          Calendar.MONTH));
    } else {
      calendar.add(Calendar.MONTH, loanDto.getPeriodicity());
      long PreviousDiffInMillies = Math.abs(
          portionDto.getRepaymentDate().getTime() - previousPortionDate.getTime());
      long previousDiff = TimeUnit.DAYS.convert(PreviousDiffInMillies, TimeUnit.MILLISECONDS);
      long NextDiffInMillies = Math.abs(
          calendar.getTime().getTime() - portionDto.getRepaymentDate().getTime());
      long nextDiff = TimeUnit.DAYS.convert(NextDiffInMillies, TimeUnit.MILLISECONDS);
      return ((double) previousDiff / nextDiff) * loanDto.getPeriodicity();
    }

  }

  private void calculateLinearLoanDetails(LoanDto loanDto, LoanPortionDto portionDto, int indexOfCurrentPortion, int nbOfPortions,
      int nbrOfGracePortions, LoanPortionDto previousPortion, List<LoanPortionDto> portions) {
    double principal = this.calculatePrincipal(loanDto);

    if (loanDto.getGracePeriod() > 0) {
      if (indexOfCurrentPortion < nbrOfGracePortions) {
        this.calculateGracePeriodValues(portionDto, indexOfCurrentPortion, previousPortion, loanDto);
      } else {
        if (loanDto.isInterestCapitalization()) {
          this.calculatePortionsAfterGracePeriodIfInterestIsCapitalizedDuringGracePeriod(portionDto, indexOfCurrentPortion, loanDto,
              previousPortion, nbrOfGracePortions, nbOfPortions, portions);
        } else {
          this.calculatePortionsAfterGracePeriodIfInterestIsNOTCapitalizedDuringGracePeriod(portionDto, indexOfCurrentPortion,
              previousPortion, loanDto, principal);
        }
      }
    } else {
      this.calculatePortionValuesWithoutGracePeriod(portionDto, indexOfCurrentPortion, loanDto, previousPortion, principal);
    }
    portionDto.setTotalRepayment(portionDto.getPrincipal() + portionDto.getInterests());
    this.calculateLastPortionInterestIfCapitalized(portionDto, indexOfCurrentPortion, nbOfPortions, loanDto);

  }

  private void calculatePortionValuesWithoutGracePeriod(LoanPortionDto portionDto, int indexOfCurrentPortion, LoanDto loanDto,
      LoanPortionDto previousPortion, double principal) {
    if (indexOfCurrentPortion == 0) {
      portionDto.setRestCapital(loanDto.getAmount());
    } else {
      portionDto.setRestCapital(previousPortion.getRestCapital() - principal + previousPortion.getInterestsCapitalization());
    }
    this.calculateInterestsAndCapitalizationInterests(portionDto, loanDto);
    portionDto.setPrincipal(principal);
  }

  private void calculatePortionsAfterGracePeriodIfInterestIsNOTCapitalizedDuringGracePeriod(LoanPortionDto portionDto,
      int indexOfCurrentPortion, LoanPortionDto previousPortion, LoanDto loanDto, double principal) {
    if (indexOfCurrentPortion == 0) {
      portionDto.setRestCapital(loanDto.getAmount());
    } else {
      portionDto.setRestCapital(
          previousPortion.getRestCapital() - previousPortion.getPrincipal() + previousPortion.getInterestsCapitalization());
    }
    this.calculateInterestsAndCapitalizationInterests(portionDto, loanDto);
    portionDto.setPrincipal(principal);
  }

  private void calculatePortionsAfterGracePeriodIfInterestIsCapitalizedDuringGracePeriod(LoanPortionDto portionDto,
      int indexOfCurrentPortion, LoanDto loanDto, LoanPortionDto previousPortion, int nbrOfGracePortions, int nbOfPortions,
      List<LoanPortionDto> portions) {
    if (indexOfCurrentPortion == nbrOfGracePortions) {
      double gracePeriodInterests = portions.stream()
          .limit(nbrOfGracePortions)
          .mapToDouble(LoanPortionDto::getInterestsCapitalization)
          .sum();
      portionDto.setRestCapital(loanDto.getAmount() + gracePeriodInterests);
      portionDto.setPrincipal(portionDto.getRestCapital() / (nbOfPortions - nbrOfGracePortions));
    } else {
      portionDto.setRestCapital(
          previousPortion.getRestCapital() - previousPortion.getPrincipal() + previousPortion.getInterestsCapitalization());
      portionDto.setPrincipal(previousPortion.getPrincipal());
    }
    double interests = this.calculateLinearLoanInterests(portionDto, loanDto);
    this.updateInterestsAfterGracePeriodIfInterestIsCapitalizedDuringGracePeriod(portionDto, interests);
  }

  private void calculateLastPortionInterestIfCapitalized(LoanPortionDto portionDto, int indexOfCurrentPortion, int nbOfPortions,
      LoanDto loanDto) {
    if (indexOfCurrentPortion == nbOfPortions - 1 && loanDto.isCapitalizedInterest()) {
      portionDto.setTotalRepayment(
          portionDto.getRestCapital() + portionDto.getInterestsCapitalization());
      portionDto.setInterests(portionDto.getTotalRepayment() - portionDto.getPrincipal());
      portionDto.setTotalInterests(
          portionDto.getInterests() + portionDto.getInterestsCapitalization());
    }
  }

  private void calculateGracePeriodValues(LoanPortionDto portionDto, int indexOfCurrentPortion, LoanPortionDto previousPortion,
      LoanDto loanDto) {
    if (indexOfCurrentPortion == 0) {
      portionDto.setRestCapital(loanDto.getAmount());
    } else {
      portionDto.setRestCapital(
          previousPortion.getRestCapital() - previousPortion.getPrincipal() + previousPortion.getInterestsCapitalization());
    }
    this.calculateInterestsAndCapitalizationInterests(portionDto, loanDto);
    portionDto.setPrincipal(0.0);
  }

  private void calculateInterestsAndCapitalizationInterests(LoanPortionDto portionDto, LoanDto loanDto) {
    double interests = this.calculateLinearLoanInterests(portionDto, loanDto);
    this.setPortionInterests(portionDto, loanDto, interests);

  }

  private void setPortionInterests(LoanPortionDto portionDto, LoanDto loanDto, double interests) {
    if (loanDto.isCapitalizedInterest() || loanDto.isInterestCapitalization()) {
      portionDto.setInterestsCapitalization(interests);
      portionDto.setInterests(0.0);
    } else {
      portionDto.setInterestsCapitalization(0.0);
      portionDto.setInterests(interests);
    }
    portionDto.setTotalInterests(interests);
  }

  private double calculateLinearLoanInterests(LoanPortionDto portionDto, LoanDto loanDto) {
    if (loanDto.isDatesEffectCalculation()) {
      return (portionDto.getRestCapital() * loanDto.getRatePercentage() * 0.01) / (12
          / portionDto.getPeriodCoeff());
    } else {
      return (portionDto.getRestCapital() * loanDto.getRatePercentage() * 0.01) / ((double) 12
          / loanDto.getPeriodicity());
    }
  }

  private LoanPortionDto getPreviousPortion(int indexOfCurrentPortion, List<LoanPortionDto> portions) {
    if (indexOfCurrentPortion != 0) {
      return portions.get(indexOfCurrentPortion - 1);
    }
    return null;
  }

  private void addPreviousPortionsUpToModificationIndex(LoanSimulationVariationDto simulationDto, List<LoanPortionDto> portions) {
    if (simulationDto.getFirstPortionModifiedIndex() != 0) {
      for (int i = 0; i < simulationDto.getFirstPortionModifiedIndex(); i++) {
        portions.add(simulationDto.getPortions().get(i));
      }
    }
  }

  private void handleModifiedPortion(LoanSimulationVariationDto simulationDto, List<LoanPortionDto> portions) {
    LoanPortionDto modifiedPortion = simulationDto.getPortions()
        .get(simulationDto.getFirstPortionModifiedIndex());

    this.calculateModifiedPortionPeriodCoeff(simulationDto, modifiedPortion);

    this.updateModifiedPortionInterests(simulationDto, modifiedPortion);

    this.updatePortionTotalRepayment(simulationDto, modifiedPortion);

    if (simulationDto.getFirstPortionModifiedIndex() == simulationDto.getPortions().size() - 1
        && simulationDto.getLoan().isCapitalizedInterest()) {
      this.adjustForCapitalizedInterest(modifiedPortion);
    }

    loanUtilsService.updateLoanPortionLinkedReceivable(modifiedPortion);

    portions.add(modifiedPortion);
  }

  private void handleSubsequentPortions(LoanSimulationVariationDto simulationDto,
      List<LoanPortionDto> portions) {
    int index = simulationDto.getFirstPortionModifiedIndex() + 1;
    while (index < simulationDto.getPortions().size()) {
      LoanPortionDto previousPortion = (index == simulationDto.getFirstPortionModifiedIndex() + 1)
          ? simulationDto.getPortions().get(simulationDto.getFirstPortionModifiedIndex())
          : portions.get(index - 1);
      LoanPortionDto portion = simulationDto.getPortions().get(index);

      this.updateRepaymentDateAndRestCapital(simulationDto, previousPortion, portion);

      this.updatePortionInterestsAndPrincipal(simulationDto, portion, index);

      this.updatePortionTotalRepayment(simulationDto, portion);

      if (index == simulationDto.getPortions().size() - 1 && simulationDto.getLoan()
          .isCapitalizedInterest()) {
        this.adjustForCapitalizedInterest(portion);
      }

      loanUtilsService.updateLoanPortionLinkedReceivable(portion);
      portions.add(portion);
      index++;
    }
  }

  private void updateRepaymentDateAndRestCapital(LoanSimulationVariationDto simulationDto, LoanPortionDto previousPortion,
      LoanPortionDto portion) {
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(previousPortion.getRepaymentDate());
    int nbOfDay = calendar.get(Calendar.DAY_OF_MONTH);
    calendar.set(Calendar.MONTH,
        calendar.get(Calendar.MONTH) + simulationDto.getLoan().getPeriodicity());
    calendar.set(Calendar.DAY_OF_MONTH, nbOfDay);
    portion.setRepaymentDate(calendar.getTime());
    double restCapital = previousPortion.getRestCapital() - previousPortion.getPrincipal()
        + previousPortion.getInterestsCapitalization();
    portion.setRestCapital(restCapital);
  }

  private void adjustForCapitalizedInterest(LoanPortionDto portion) {
    double totalRepayment = portion.getRestCapital() + portion.getInterestsCapitalization();
    double interests = totalRepayment - portion.getPrincipal();
    double totalInterests = portion.getInterests() + portion.getInterestsCapitalization();

    portion.setTotalRepayment(totalRepayment);
    portion.setInterests(interests);
    portion.setTotalInterests(totalInterests);
  }

  private void calculateModifiedPortionPeriodCoeff(LoanSimulationVariationDto simulationDto,
      LoanPortionDto modifiedPortion) {
    Calendar previousCalendar = Calendar.getInstance();
    previousCalendar.setTime(
        (simulationDto.getFirstPortionModifiedIndex() == 0) ? simulationDto.getLoan()
            .getSignatureDate()
            : simulationDto.getPortions().get(simulationDto.getFirstPortionModifiedIndex() - 1)
                .getRepaymentDate());
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(modifiedPortion.getRepaymentDate());

    if (calendar.get(Calendar.DAY_OF_MONTH) == previousCalendar.get(Calendar.DAY_OF_MONTH)) {
      int yearDifference = calendar.get(Calendar.YEAR) - previousCalendar.get(Calendar.YEAR);
      double monthDiff =
          (yearDifference * 12 + calendar.get(Calendar.MONTH)) - previousCalendar.get(
              Calendar.MONTH);
      modifiedPortion.setPeriodCoeff(monthDiff);
    } else {
      int nbOfDay = calendar.get(Calendar.DAY_OF_MONTH);
      calendar.add(Calendar.MONTH, simulationDto.getLoan().getPeriodicity());
      calendar.set(Calendar.DAY_OF_MONTH, nbOfDay);
      Date previousDate =
          (simulationDto.getFirstPortionModifiedIndex() == 0) ? simulationDto.getLoan()
              .getSignatureDate()
              : simulationDto.getPortions().get(simulationDto.getFirstPortionModifiedIndex() - 1)
                  .getRepaymentDate();
      long PreviousDiffInMillies = Math.abs(
          modifiedPortion.getRepaymentDate().getTime() - previousDate.getTime());
      long previousDiff = TimeUnit.DAYS.convert(PreviousDiffInMillies, TimeUnit.MILLISECONDS);
      long NextDiffInMillies = Math.abs(
          calendar.getTime().getTime() - modifiedPortion.getRepaymentDate().getTime());
      long nextDiff = TimeUnit.DAYS.convert(NextDiffInMillies, TimeUnit.MILLISECONDS);
      double coeff = ((double) previousDiff / nextDiff) * simulationDto.getLoan().getPeriodicity();
      modifiedPortion.setPeriodCoeff(coeff);
    }
  }

  private void updateModifiedPortionInterests(LoanSimulationVariationDto simulationDto,
      LoanPortionDto modifiedPortion) {
    int nbOfGracePeriodPortions = this.calculateNumberOfGracePortions(simulationDto.getLoan());
    if (this.isLinearLoan(simulationDto.getLoan())) {
      double interests = this.calculateModifiedPortionLinearLoanInterests(modifiedPortion, simulationDto.getLoan());
      if (simulationDto.getFirstPortionModifiedIndex() < nbOfGracePeriodPortions) {
        this.setPortionInterests(modifiedPortion, simulationDto.getLoan(), interests);
        modifiedPortion.setPrincipal(0.0);
      } else if (simulationDto.getLoan().isInterestCapitalization()) {
        this.updatePrincipalAfterGracePeriodIfInterestIsCapitalizedDuringGracePeriod(simulationDto.getFirstPortionModifiedIndex(),
            modifiedPortion, nbOfGracePeriodPortions, simulationDto);
        this.updateInterestsAfterGracePeriodIfInterestIsCapitalizedDuringGracePeriod(modifiedPortion, interests);
      } else {
        double principal = this.calculatePrincipal(simulationDto.getLoan());
        modifiedPortion.setPrincipal(principal);
        this.setPortionInterests(modifiedPortion, simulationDto.getLoan(), interests);
      }
    } else if (this.isConstantLoan(simulationDto.getLoan())) {
      this.updateConstantLoanInterestsAndPrincipal(modifiedPortion, simulationDto, nbOfGracePeriodPortions,
          simulationDto.getFirstPortionModifiedIndex());
    }
  }

  private void updateConstantLoanInterestsAndPrincipal(LoanPortionDto portionDto, LoanSimulationVariationDto simulationDto,
      int nbOfGracePeriodPortions, int portionIndex) {
    double interests = this.calculateModifiedPortionConstantLoanInterests(portionDto.getRestCapital(), simulationDto.getLoan(), portionDto,
        portionDto.getPeriodCoeff());
    if (simulationDto.getLoan().isInterestCapitalization() && simulationDto.getLoan().getGracePeriod() > 0) {
      if (portionIndex < nbOfGracePeriodPortions) {
        portionDto.setInterestsCapitalization(interests);
        portionDto.setInterests(0.0);
        portionDto.setTotalRepayment(0.0);
      } else {
        portionDto.setInterests(interests);
        portionDto.setInterestsCapitalization(0.0);
        portionDto.setPrincipal(portionDto.getTotalRepayment() - portionDto.getInterests());
      }
    } else {
      if (portionIndex == 0) {
        portionDto.setRestCapital(simulationDto.getLoan().getAmount());
      } else {
        double initialCapital = this.getInitialCapital(portionIndex, simulationDto.getLoan(),
            simulationDto.getPortions().get(portionIndex - 1));
        portionDto.setRestCapital(initialCapital);
      }
      double amountToBePaid = this.getPortionTotalRepayment(portionIndex, nbOfGracePeriodPortions, simulationDto.getLoan(), interests,
          simulationDto.getLoan().getAmount());
      portionDto.setInterests(interests);
      portionDto.setInterestsCapitalization(0.0);
      portionDto.setTotalInterests(interests);
      portionDto.setTotalRepayment(amountToBePaid);
      portionDto.setPrincipal(amountToBePaid - interests);
    }
  }

  private double calculateModifiedPortionLinearLoanInterests(LoanPortionDto portionDto, LoanDto loanDto) {
    if (loanDto.isDatesEffectCalculation()) {
      return (portionDto.getRestCapital() * portionDto.getInterestRate() * 0.01) / (12
          / portionDto.getPeriodCoeff());
    } else {
      return (portionDto.getRestCapital() * portionDto.getInterestRate() * 0.01) / ((double) 12
          / loanDto.getPeriodicity());
    }
  }

  private double calculateModifiedPortionConstantLoanInterests(double initialCapital, LoanDto loanDto, LoanPortionDto modifiedPortion,
      double periodCoeff) {
    if (loanDto.isDatesEffectCalculation()) {
      return (initialCapital * modifiedPortion.getInterestRate() * 0.01) / (12
          / periodCoeff);
    } else {
      return (initialCapital * modifiedPortion.getInterestRate() * 0.01) / ((double) 12
          / loanDto.getPeriodicity());
    }
  }

  private void updatePortionInterestsAndPrincipal(LoanSimulationVariationDto simulationDto,
      LoanPortionDto portion, int currentPortionIndex) {
    int nbOfGracePeriodPortions = this.calculateNumberOfGracePortions(simulationDto.getLoan());
    if (this.isLinearLoan(simulationDto.getLoan())) {
      if (currentPortionIndex < nbOfGracePeriodPortions) {
        this.calculateInterestsAndCapitalizationInterests(portion, simulationDto.getLoan());
        portion.setPrincipal(0.0);
      } else if (simulationDto.getLoan().isInterestCapitalization()) {
        double interests = this.calculateLinearLoanInterests(portion, simulationDto.getLoan());
        this.updateInterestsAfterGracePeriodIfInterestIsCapitalizedDuringGracePeriod(portion, interests);
        this.updatePrincipalAfterGracePeriodIfInterestIsCapitalizedDuringGracePeriod(currentPortionIndex, portion, nbOfGracePeriodPortions,
            simulationDto);
      } else {
        double principal = this.calculatePrincipal(simulationDto.getLoan());
        portion.setPrincipal(principal);
        this.calculateInterestsAndCapitalizationInterests(portion, simulationDto.getLoan());
      }
    } else if (this.isConstantLoan(simulationDto.getLoan())) {
      this.updateConstantLoanInterestsAndPrincipal(portion, simulationDto, nbOfGracePeriodPortions, currentPortionIndex);
    }

  }

  private void updatePrincipalAfterGracePeriodIfInterestIsCapitalizedDuringGracePeriod(int currentPortionIndex, LoanPortionDto portionDto,
      int nbOfGracePeriodPortions, LoanSimulationVariationDto simulationDto) {
    int nbOfPortions = this.calculateNumberOfPortions(simulationDto.getLoan());
    if (currentPortionIndex == nbOfGracePeriodPortions) {
      portionDto.setPrincipal(portionDto.getRestCapital() / (nbOfPortions - nbOfGracePeriodPortions));
    } else {
      portionDto.setPrincipal(simulationDto.getPortions().get(currentPortionIndex - 1).getPrincipal());
    }
  }

  private void updateInterestsAfterGracePeriodIfInterestIsCapitalizedDuringGracePeriod(LoanPortionDto portionDto, double interests) {
    portionDto.setTotalInterests(interests);
    portionDto.setInterestsCapitalization(0.0);
    portionDto.setInterests(interests);
  }

  private void updatePortionTotalRepayment(LoanSimulationVariationDto simulationDto, LoanPortionDto portion) {
    if (this.isLinearLoan(simulationDto.getLoan())) {
      portion.setTotalRepayment(portion.getPrincipal() + portion.getInterests());

    }
  }

  private boolean isLinearLoan(LoanDto loanDto) {
    return loanDto.getType().equals(LoanType.LINEAR);
  }

  private boolean isConstantLoan(LoanDto loanDto) {
    return loanDto.getType().equals(LoanType.CONSTANT);
  }
}
