package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.enumerations.DatePeriodEnum;
import com.africinvest.erp.enumerations.PeriodTypeEnum;
import com.africinvest.erp.enumerations.YearTypeEnum;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Embeddable
@Audited
@Getter
@Setter
public class Period {

  private static final String DELIMITER = ".";
  public static final int IDENTIFIER_PREFIX_LENGTH = 2;

  @ManyToOne
  private OrderedParameter scenario;

  @Enumerated(EnumType.STRING)
  private DatePeriodEnum periodOrDate;

  @Enumerated(EnumType.STRING)
  private PeriodTypeEnum periodType;

  private Date exactDate;

  private String value;

  @Column(nullable = true)
  private Integer year;

  @Enumerated(EnumType.STRING)
  private YearTypeEnum yearType;

  private String identifier;

  public Period() {
  }

  public Period(DatePeriodEnum periodOrDate, String identifier) {
    this.periodOrDate = periodOrDate;
    this.identifier = identifier;
  }

  public Period(DatePeriodEnum periodOrDate, String identifier, Date exactDate) {
    this.periodOrDate = periodOrDate;
    this.identifier = identifier;
    this.exactDate = exactDate;
  }

  public Period(String identifier) {
    this.identifier = identifier;
  }

  public Period(DatePeriodEnum periodOrDate, YearTypeEnum yearType, Date exactDate,
      OrderedParameter scenario,
      String identifier) {
    this.scenario = scenario;
    this.periodOrDate = periodOrDate;
    this.exactDate = exactDate;
    this.yearType = yearType;
    this.identifier = identifier;
  }

  public Period(DatePeriodEnum periodOrDate, YearTypeEnum yearType, PeriodTypeEnum periodType,
      String value,
      Integer year, OrderedParameter scenario, String identifier) {
    this.periodOrDate = periodOrDate;
    this.yearType = yearType;
    this.periodType = periodType;
    this.value = value;
    this.year = year;
    this.scenario = scenario;
    this.identifier = identifier;
  }

  public Period(DatePeriodEnum periodOrDate, OrderedParameter scenario, PeriodTypeEnum periodType,
      String value,
      Date exactDate, int year) {
    this.periodOrDate = periodOrDate;
    this.scenario = scenario;
    this.periodType = periodType;
    this.value = value;
    this.exactDate = exactDate;
    this.year = year;
  }

  public String generateIdentifier() throws ParseException {
    String identifier;
    identifier = (yearType.equals(YearTypeEnum.CALENDAR_YEAR)) ? "CY" : "FY";
    if (periodOrDate.equals(DatePeriodEnum.DATE)) {
      SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
      String exactDate = format.format(this.exactDate);
      identifier += DELIMITER + exactDate;
    } else {
      if (this.periodType.equals(PeriodTypeEnum.MONTH)) {
        Date date = new SimpleDateFormat("MMMM", Locale.ENGLISH).parse(this.value);
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        identifier += DELIMITER + (cal.get(Calendar.MONTH) + 1) + "M";
      } else {
        identifier += DELIMITER + this.value;
      }
      identifier += DELIMITER + this.year.toString();
    }
    identifier += DELIMITER + this.scenario.getValue().substring(0, IDENTIFIER_PREFIX_LENGTH).toUpperCase();

    return identifier;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Period period = (Period) o;
    return Objects.equals(identifier, period.identifier);
  }

  @Override
  public int hashCode() {
    return Objects.hash(identifier);
  }
}
