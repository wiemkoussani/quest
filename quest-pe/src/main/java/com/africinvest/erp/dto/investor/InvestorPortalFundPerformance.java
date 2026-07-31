package com.africinvest.erp.dto.investor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorPortalFundPerformance implements Comparable<InvestorPortalFundPerformance> {

  private long id;

  private int year;

  private String fundShortName;

  private String Currency;

  private double investorCommitments;

  private double paidInCapital;

  private double fundSize;

  private double distributedCapital;

  private double uncalledCapital;

  private float paidInPercentage;

  private float heldPercentage;

  private Double residualValue;

  private double dpi;

  private double rvpi;

  private double tvpi;

  private Double netIRR;

  private double totalValue;

  private Double grossIRR;

  @Override
  public int compareTo(InvestorPortalFundPerformance obj) {
    return Integer.valueOf(this.getYear()).compareTo(Integer.valueOf(obj.getYear()));
  }

}
