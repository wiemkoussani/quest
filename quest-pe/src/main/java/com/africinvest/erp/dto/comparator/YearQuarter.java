package com.africinvest.erp.dto.comparator;

import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class YearQuarter {

  Date start;
  Date end;
  int year;
  int index;

  public YearQuarter(int year, int index, Date start, Date end) {
    this.start = start;
    this.end = end;
    this.year = year;
    this.index = index;
  }
}
