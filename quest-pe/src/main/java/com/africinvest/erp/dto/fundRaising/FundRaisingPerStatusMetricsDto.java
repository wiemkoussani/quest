package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.domain.parameter.Parameter;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingPerStatusMetricsDto implements Comparable<FundRaisingPerStatusMetricsDto> {

  private Long id;

  private String name;

  private Double amount;

  private Double high;

  private Double low;

  private float amountPercentage;

  public FundRaisingPerStatusMetricsDto(Parameter parameter) {
    this.id = parameter.getId();
    this.name = parameter.getValue();
    this.amount = 0d;
    this.high = 0d;
    this.low = 0d;
  }

  @Override
  public int hashCode() {
    return this.id.intValue();
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof FundRaisingPerStatusMetricsDto dto) {
      if (dto.getId().equals(this.id)) {
        isEqual = true;
      }
    }
    return isEqual;
  }

  @Override
  public int compareTo(FundRaisingPerStatusMetricsDto metrics) {
    return this.name.compareTo(metrics.getName());
  }

  public void addAmounts(Double amount, Double high, Double low) {
    this.amount += amount;
    this.high += high;
    this.low += low;
  }

}
