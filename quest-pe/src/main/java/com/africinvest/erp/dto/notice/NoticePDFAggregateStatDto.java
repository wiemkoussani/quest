package com.africinvest.erp.dto.notice;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticePDFAggregateStatDto {

  private Double aggregateFundCommitmentsAsOfToday;

  private Double aggregateUndrawnCommitmentsAsOfToday;

  private Double aggregateUndrawnCommitmentsFollowingNotice;

  private float commitmentPercentage;

  public NoticePDFAggregateStatDto() {
    this.aggregateFundCommitmentsAsOfToday = 0.0;
  }

}
