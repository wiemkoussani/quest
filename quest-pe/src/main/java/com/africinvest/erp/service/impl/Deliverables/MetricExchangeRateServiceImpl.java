package com.africinvest.erp.service.impl.Deliverables;

import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.dto.deal.DealMetricInfoDto;
import com.africinvest.erp.dto.deliverables.MetricForexRateInfoDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.ForexDto;
import com.africinvest.erp.dto.parameter.RatesDto;
import com.africinvest.erp.enumerations.DatePeriodEnum;
import com.africinvest.erp.enumerations.YearTypeEnum;
import com.africinvest.erp.exception.DeliverableTokenIdentifierIsUndefinedException;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceRepository;
import com.africinvest.erp.service.Deliverables.IMetricExchangeRateService;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.importExcel.ITemplateDataImportConverterService;
import com.africinvest.utils.DateUtileService;
import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class MetricExchangeRateServiceImpl implements IMetricExchangeRateService {

  public static final int MONTH_INDEX_DECEMBER = 12;
  public static final int DECEMBER_DAYS = 31;
  private final IForexService forexService;
  private final MetricTemplateInstanceRepository metricTemplateInstanceRepository;
  private final DateUtileService dateUtileService;
  private final ITemplateDataImportConverterService templateDataImportConverterService;

  @Override
  public MetricForexRateInfoDto getForexRateInfoForInstance(DealMetricInfoDto dealMetricInfo, Period instancePeriod, boolean isLcToFc) {
    MetricForexRateInfoDto forexRateInfo = null;
    if (dealMetricInfo != null && Boolean.TRUE.equals(dealMetricInfo.getIsFCY())) {
      if (dealMetricInfo.getCompanyCurrency() != null &&
          (dealMetricInfo.getFirstFundCurrency() != null || dealMetricInfo.getSecondFundCurrency() != null) &&
          dealMetricInfo.getCompanyClosingDate() != null) {
        if (instancePeriod != null && this.isValidInstancePeriod(instancePeriod)) {

          if (instancePeriod.getYearType() != null && instancePeriod.getYearType().equals(YearTypeEnum.FISCAL_YEAR)) { //FY Calendar
            List<LocalDate> yearFiscalInterval = this.getYearFiscalInterval(instancePeriod, dealMetricInfo.getCompanyClosingDate());
            ForexDto forexRate = this.getForexRate(forexService.getAllForexDesc(), yearFiscalInterval);
            if (forexRate != null && !forexRate.getRates().isEmpty() && forexRate.getCurrency() != null) {
              forexRateInfo = this.getMetricForexRateInfo(forexRate, dealMetricInfo, isLcToFc);
            }
          } else {
            // CY Calendar
            List<LocalDate> yearCalendarInterval = this.getYearCalendarInterval(instancePeriod);
            ForexDto forexRate = this.getForexRate(forexService.getAllForexDesc(), yearCalendarInterval);
            if (forexRate != null && !forexRate.getRates().isEmpty() && forexRate.getCurrency() != null) {
              forexRateInfo = this.getMetricForexRateInfo(forexRate, dealMetricInfo, isLcToFc);
            }
          }
        }
      }
    }
    return forexRateInfo;
  }

  @Override
  public LocalDate getForexRateByIdentifier(DealMetricInfoDto dealMetricInfo, Period instancePeriod, boolean isLcToFc) {
    LocalDate forexDateInfo = null;
    if (dealMetricInfo != null && Boolean.TRUE.equals(dealMetricInfo.getIsFCY())) {
      if (dealMetricInfo.getCompanyCurrency() != null &&
          (dealMetricInfo.getFirstFundCurrency() != null || dealMetricInfo.getSecondFundCurrency() != null) &&
          dealMetricInfo.getCompanyClosingDate() != null) {
        if (instancePeriod != null && this.isValidInstancePeriod(instancePeriod)) {

          if (instancePeriod.getYearType() != null && instancePeriod.getYearType().equals(YearTypeEnum.FISCAL_YEAR)) { //FY Calendar
            List<LocalDate> yearFiscalInterval = this.getYearFiscalInterval(instancePeriod, dealMetricInfo.getCompanyClosingDate());
            forexDateInfo = this.getStrictForexRate(forexService.getAllForexDesc(), yearFiscalInterval);

          } else { // CY Calendar
            List<LocalDate> yearCalendarInterval = this.getYearCalendarInterval(instancePeriod);
            forexDateInfo = this.getStrictForexRate(forexService.getAllForexDesc(), yearCalendarInterval);
          }
        }
      }
    }
    return forexDateInfo;
  }

  private LocalDate getStrictForexRate(List<ForexDto> forexRates, List<LocalDate> interval) {
    LocalDate forexResult = null;
    if (!forexRates.isEmpty()) {
      for (ForexDto forex : forexRates) {
        LocalDate forexDate = this.getForexRateDate(forex);
        if (this.checkDateInInterval(forexDate, interval)) {
          return forexDate;
        }
      }
    }
    return forexResult;
  }

  private List<LocalDate> getYearCalendarInterval(Period period) {
    List<LocalDate> newInterval = new ArrayList<>();
    LocalDate start = LocalDate.now();
    LocalDate end = LocalDate.now();

    if (period.getPeriodOrDate().equals(DatePeriodEnum.DATE)) {
      Calendar calendar = Calendar.getInstance();
      calendar.setTime(period.getExactDate());
      start = LocalDate.of(calendar.get(Calendar.YEAR), 1, 1);
      end = LocalDate.of(calendar.get(Calendar.YEAR), MONTH_INDEX_DECEMBER, DECEMBER_DAYS);
    } else if (period.getPeriodOrDate().equals(DatePeriodEnum.PERIOD)) {
      start = LocalDate.of(period.getYear(), 1, 1);
      end = LocalDate.of(period.getYear(), MONTH_INDEX_DECEMBER, DECEMBER_DAYS);
    }
    newInterval.add(start);
    newInterval.add(end);
    return newInterval;
  }

  private MetricForexRateInfoDto getMetricForexRateInfo(ForexDto forexRate, DealMetricInfoDto dealMetricInfo, boolean isLcToFc) {
    MetricForexRateInfoDto forexRateInfo = null;
    List<CurrencyDto> currencies = new ArrayList<>();
    this.removeCurrenciesSortRanks(forexRate, dealMetricInfo);
    forexRate.getRates().forEach(rateDto -> currencies.add(rateDto.getCurrency()));
    if (forexRate.getCurrency().equals(dealMetricInfo.getCompanyCurrency()) || currencies.contains(dealMetricInfo.getCompanyCurrency())) {
      double dCRate = this.getExchangeRate(forexRate, dealMetricInfo.getCompanyCurrency());
      if ((dealMetricInfo.getFirstFundCurrency() != null && (forexRate.getCurrency().equals(dealMetricInfo.getFirstFundCurrency())
          || currencies.contains(dealMetricInfo.getFirstFundCurrency())))
          || (dealMetricInfo.getSecondFundCurrency() != null && (forexRate.getCurrency().equals(dealMetricInfo.getSecondFundCurrency())
          || currencies.contains(dealMetricInfo.getSecondFundCurrency())))) {
        double fCRate = this.getExchangeRateBasedOnInfo(forexRate, dealMetricInfo);
        if (dCRate != 0 && fCRate != 0) {
          forexRateInfo = new MetricForexRateInfoDto();
          if (isLcToFc) {
            //Calculate rate LCY to FCY
            forexRateInfo.setLcToFc(true);
            forexRateInfo.setLcToFcRate(fCRate / dCRate);
          } else {
            //Calculate rate FCY to LCY
            forexRateInfo.setFcToLC(true);
            forexRateInfo.setFcToLcRate(dCRate / fCRate);
          }
        }
      }
    }
    return forexRateInfo;
  }

  private void removeCurrenciesSortRanks(ForexDto forexRate, DealMetricInfoDto dealMetricInfo) {
    dealMetricInfo.getCompanyCurrency().setSortRank(null);
    if (dealMetricInfo.getFirstFundCurrency() != null) {
      dealMetricInfo.getFirstFundCurrency().setSortRank(null);
    }
    if (dealMetricInfo.getSecondFundCurrency() != null) {
      dealMetricInfo.getSecondFundCurrency().setSortRank(null);
    }
    forexRate.getCurrency().setSortRank(null);
    forexRate.getRates().forEach(ratesDto -> ratesDto.getCurrency().setSortRank(null));
  }

  private double getExchangeRateBasedOnInfo(ForexDto forexRate, DealMetricInfoDto dealMetricInfo) {
    if (Boolean.TRUE.equals(dealMetricInfo.getIsSecondFCY())) {
      return this.getExchangeRate(forexRate, dealMetricInfo.getSecondFundCurrency());
    } else {
      return this.getExchangeRate(forexRate, dealMetricInfo.getFirstFundCurrency());
    }
  }

  private double getExchangeRate(ForexDto forexRate, CurrencyDto currency) {
    double exchangeRate;
    if (forexRate.getCurrency().equals(currency)) {
      exchangeRate = 1;
    } else {
      RatesDto rate = forexRate.getRates().stream()
          .filter(rateDto -> rateDto.getCurrency().equals(currency)).toList().stream().findFirst().orElse(null);
      exchangeRate = rate != null ? rate.getRate() : 0;
    }
    return exchangeRate;
  }

  private ForexDto getForexRate(List<ForexDto> forexRates, List<LocalDate> interval) {
    ForexDto forexResult = null;
    if (!forexRates.isEmpty()) {
      for (ForexDto forex : forexRates) {
        LocalDate forexDate = this.getForexRateDate(forex);
        if (this.checkDateInInterval(forexDate, interval) || forexDate.isBefore(interval.get(0))) {
          return forex;
        }
      }
    }
    return forexResult;
  }

  private LocalDate getForexRateDate(ForexDto forex) {
//    add offSet hours to fix the date
    Date forexDate = forex.getDate();
    return forexDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
  }

  private boolean checkDateInInterval(LocalDate date, List<LocalDate> interval) {
    LocalDate startDate = interval.get(0);
    LocalDate endDate = interval.get(1);
    return !date.isBefore(startDate) && !date.isAfter(endDate);
  }

  private List<LocalDate> getYearFiscalInterval(Period period, Date closingDate) {
    List<LocalDate> newInterval = new ArrayList<>();
    LocalDate start = LocalDate.now();
    if (period.getPeriodOrDate().equals(DatePeriodEnum.DATE)) {
      Calendar calendar = Calendar.getInstance();
      calendar.setTime(period.getExactDate());
      start = LocalDate.of(calendar.get(Calendar.YEAR), 1, 1);
    } else if (period.getPeriodOrDate().equals(DatePeriodEnum.PERIOD)) {
      start = LocalDate.of(period.getYear(), 1, 1);
    }
    LocalDate fiscalStart = this.getFiscalDate(start, this.getClosingDate(closingDate));
    newInterval.add(fiscalStart);
    newInterval.add(fiscalStart.plusYears(1).minusDays(1));
    return newInterval;
  }

  public LocalDate getFiscalDate(LocalDate date, LocalDate closingDate) {
    int dayOfMonth = closingDate.getDayOfMonth();
    int month = closingDate.getMonthValue() - 1;
    LocalDate fiscalDate = date.plusMonths(month).plusDays(dayOfMonth);
    if (date.getMonth() == Month.DECEMBER && date.getDayOfMonth() == DECEMBER_DAYS) {
      return fiscalDate;
    } else {
      return fiscalDate.minusYears(1);
    }
  }

  private boolean isValidInstancePeriod(Period period) {
    if (period.getPeriodOrDate().equals(DatePeriodEnum.DATE) || period.getPeriodOrDate().equals(DatePeriodEnum.PERIOD)) {
      if (period.getIdentifier() != null || period.getExactDate() != null) {
        return true;
      }
    }
    return false;
  }

  private LocalDate getClosingDate(Date closingDate) {
    return closingDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
  }

  //END

  //GET FOREX RATES
  //Calculate new value after insert value
  public String getConvertedMetricValue(String value, String originalValue, Long metricTemplateInstanceId, String identifier,
      DealMetricInfoDto dealMetricInfo, boolean withUnit) {
    if (dealMetricInfo != null && Boolean.TRUE.equals(dealMetricInfo.getIsFCY()) && withUnit) {
      Period period = this.getPeriodForConvertedMetricValue(metricTemplateInstanceId, identifier);
      MetricForexRateInfoDto forexRateInfo = this.getForexRateInfo(dealMetricInfo, period, false);
      return this.getMetricValueAfterForexConversion(value, originalValue, forexRateInfo);
    }
    return value;
  }

  private Period getPeriodForConvertedMetricValue(Long metricTemplateInstanceId, String identifier) {
    Period period = null;
    if (metricTemplateInstanceId != null) {
      MetricTemplateInstance metricTemplateInstance = metricTemplateInstanceRepository.findById(metricTemplateInstanceId).orElse(null);
      period = metricTemplateInstance == null ? null : metricTemplateInstance.getPeriod();
    } else if (identifier != null) {
      period = this.getPeriodForConvertedMetricValue(identifier);
    }
    return period;
  }

  private Period getPeriodForConvertedMetricValue(String identifier) {
    Period period = null;
    if (identifier != null) {
      try {
        period = this.templateDataImportConverterService.createPeriodFromIdentifier(identifier);
      } catch (DeliverableTokenIdentifierIsUndefinedException e) {
        throw new RuntimeException(e);
      }
    }
    return period;
  }

  public MetricForexRateInfoDto getForexRateInfo(DealMetricInfoDto dealMetricInfo, Period period, boolean isFcToLC) {
    MetricForexRateInfoDto forexRateInfo;
    if (dealMetricInfo != null && period != null && Boolean.TRUE.equals(dealMetricInfo.getIsFCY())) {
      forexRateInfo = this.getForexRateInfoForInstance(dealMetricInfo, period, isFcToLC);
    } else {
      forexRateInfo = new MetricForexRateInfoDto();
      forexRateInfo.setFcToLC(false);
      forexRateInfo.setLcToFc(false);
    }
    return forexRateInfo;
  }

  public boolean checkForexRateInfoValidity(DealMetricInfoDto dealMetricInfo, Period period) {
    MetricForexRateInfoDto forexRateInfo = null;
    if (dealMetricInfo != null && period != null) {
      forexRateInfo = this.getForexRateInfoForInstance(dealMetricInfo, period, true);
    }
    return forexRateInfo != null;
  }

  public String getMetricValueAfterForexConversion(String value, MetricForexRateInfoDto forexRateInfo) {
    if (forexRateInfo != null) {
      if (forexRateInfo.isLcToFc() || forexRateInfo.isFcToLC()) {
        value = this.convertMetricValue(value, forexRateInfo);
      }
    }

    return value;
  }

  private String getMetricValueAfterForexConversion(String value, String originalValue, MetricForexRateInfoDto forexRateInfo) {
    if (forexRateInfo != null) {
      if (forexRateInfo.isLcToFc() || forexRateInfo.isFcToLC()) {
        value = this.convertMetricValue(value, forexRateInfo);
      } else {
        value = originalValue;
      }
    } else {
      value = originalValue;
    }
    return value;
  }

  private String convertMetricValue(String value, MetricForexRateInfoDto forexRateInfo) {
    if (value == null) {
      return null;
    } else {
      double number = Double.parseDouble(value);
      if (forexRateInfo.isLcToFc()) {
        number = number * forexRateInfo.getLcToFcRate();
      } else {
        number = number * forexRateInfo.getFcToLcRate();
      }
      return Double.toString(number);
    }
  }

  public List<String> checkForexRateInfoValidityForMetricTemplateInstances(List<Period> spreadsheetIdentifiers,
      DealMetricInfoDto dealMetricInfo) {
    List<String> invalidPeriodsIdentifiers = new ArrayList<>();
    if (dealMetricInfo != null && Boolean.TRUE.equals(dealMetricInfo.getIsFCY())) {
      for (Period spreadsheetIdentifier : spreadsheetIdentifiers) {
        boolean forexRateValid = this.checkForexRateInfoValidity(dealMetricInfo, spreadsheetIdentifier);
        String identifier = spreadsheetIdentifier.getIdentifier();
        if (!forexRateValid && !invalidPeriodsIdentifiers.contains(identifier)) {
          invalidPeriodsIdentifiers.add(identifier);
        }
      }
    }
    return invalidPeriodsIdentifiers;
  }

  @Override
  public String getMetricsCurrency(DealMetricInfoDto dealMetricInfo) {
    String currency = null;
    if (dealMetricInfo != null) {
      if (Boolean.TRUE.equals(dealMetricInfo.getIsFCY())) {
        if (Boolean.TRUE.equals(dealMetricInfo.getIsSecondFCY())) {
          currency = dealMetricInfo.getSecondFundCurrency() != null ? dealMetricInfo.getSecondFundCurrency().getName() : null;
        } else {
          currency = dealMetricInfo.getFirstFundCurrency() != null ? dealMetricInfo.getFirstFundCurrency().getName() : null;
        }
      } else {
        currency = dealMetricInfo.getCompanyCurrency() != null ? dealMetricInfo.getCompanyCurrency().getName() : null;
      }
    }
    return currency;
  }
}
