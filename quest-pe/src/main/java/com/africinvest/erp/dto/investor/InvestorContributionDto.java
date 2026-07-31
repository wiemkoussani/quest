package com.africinvest.erp.dto.investor;

import java.util.ArrayList;
import java.util.List;

public class InvestorContributionDto {

  private String label;
  private Double totalAmount;
  private Double shareInEuro;
  private Double sharePercentage;
  private String remark;
  private List<InvestorContributionDto> subContributions;

  public InvestorContributionDto() {
    this.subContributions = new ArrayList<InvestorContributionDto>();
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public Double getTotalAmount() {
    return totalAmount;
  }

  public void setTotalAmount(Double totalAmount) {
    this.totalAmount = totalAmount;
  }

  public Double getShareInEuro() {
    return shareInEuro;
  }

  public void setShareInEuro(Double shareInEuro) {
    this.shareInEuro = shareInEuro;
  }

  public Double getSharePercentage() {
    return sharePercentage;
  }

  public void setSharePercentage(Double sharePercentage) {
    this.sharePercentage = sharePercentage;
  }

  public String getRemark() {
    return remark;
  }

  public void setRemark(String remark) {
    this.remark = remark;
  }

  public List<InvestorContributionDto> getSubContributions() {
    return subContributions;
  }

  public void setSubContributions(List<InvestorContributionDto> subContributions) {
    this.subContributions = subContributions;
  }
}
