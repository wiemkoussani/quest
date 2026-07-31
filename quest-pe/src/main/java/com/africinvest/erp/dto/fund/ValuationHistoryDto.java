package com.africinvest.erp.dto.fund;

import com.africinvest.utils.constants.DateFormatConstants;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ValuationHistoryDto {

  private Date calculationDate;

  private Double distributed;

  private Float dpi;

  private Double fairValue;

  private FundNameDto fund;

  private Double grossIrr;

  private Long id;

  private Double netIrrAfterCarried;

  private Double netIrr;

  private Double otherAssets;

  private Double otherLiabilities;

  private Double paidIn;

  private Float rvpi;

  private Double residualValue;

  private Double totalValue;

  private Float tvpi;

  private Double totalCommitted;

  private Double navAL;

  private Double remainingAvailbleForDrowdown;

  private Double investedInPortfolioCompanies;

  private Double additionalCommitmentToPortfolioCompanies;

  private Double totalInvestedInPortfolioCompanies;

  private Double netCapitalContributed;

  private Double additionalPlannedForFollowOnInvestments;

  private Double netOperatingExpenses;

  private Double realizedPortfolioGainsLosses;

  private Double unrealizedPortfolioGainsLosses;

  private Double navPTF;

  private Double contignementLiabilities;

  private Long permissionLevel = 0L;

  public Map<String, String> toMap() {
    Map<String, String> map = new HashMap<>();
    Field[] fields = this.getClass().getDeclaredFields();
    SimpleDateFormat dateFormat = new SimpleDateFormat(DateFormatConstants.YEAR_MONTH_DAY);

    for (Field field : fields) {
      try {
        field.setAccessible(true);
        Object value = field.get(this);
        if (value != null) {
          if (value instanceof Date date) {
            map.put(field.getName(), dateFormat.format(date));
          } else {
            map.put(field.getName(), value.toString());
          }
        } else {
          map.put(field.getName(), "null");
        }
      } catch (IllegalAccessException e) {
        Logger logger = LoggerFactory.getLogger(getClass());
        logger.error("Failed to parse", e);
      }
    }
    return map;
  }

  public Date getCalculationDate() {
    return calculationDate;
  }

  public void setCalculationDate(Date calculationDate) {
    this.calculationDate = calculationDate;
  }

  public Double getDistributed() {
    return distributed;
  }

  public void setDistributed(Double distributed) {
    this.distributed = distributed;
  }

  public Float getDpi() {
    return dpi;
  }

  public void setDpi(Float dpi) {
    this.dpi = dpi;
  }

  public Double getFairValue() {
    return fairValue;
  }

  public void setFairValue(Double fairValue) {
    this.fairValue = fairValue;
  }

  public FundNameDto getFund() {
    return fund;
  }

  public void setFund(FundNameDto fund) {
    this.fund = fund;
  }

  public Double getGrossIrr() {
    return grossIrr;
  }

  public void setGrossIrr(Double grossIrr) {

    if (grossIrr != null) {
      this.grossIrr = grossIrr;
    } else {
      this.grossIrr = 0d;
    }
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Double getNetIrrAfterCarried() {
    return netIrrAfterCarried;
  }

  public void setNetIrrAfterCarried(Double netIrrAfterCarried) {
    this.netIrrAfterCarried = netIrrAfterCarried;
  }

  public Double getNetIrr() {
    return netIrr;
  }

  public void setNetIrr(Double netIrr) {
    if (netIrr != null) {
      this.netIrr = netIrr;
    } else {
      this.netIrr = 0d;
    }
  }

  public Double getOtherAssets() {
    return otherAssets;
  }

  public void setOtherAssets(Double otherAssets) {
    this.otherAssets = otherAssets;
  }

  public Double getOtherLiabilities() {
    return otherLiabilities;
  }

  public void setOtherLiabilities(Double otherLiabilities) {
    this.otherLiabilities = otherLiabilities;
  }

  public Double getPaidIn() {
    return paidIn;
  }

  public void setPaidIn(Double paidIn) {
    this.paidIn = paidIn;
  }

  public Float getRvpi() {
    return rvpi;
  }

  public void setRvpi(Float rvpi) {
    this.rvpi = rvpi;
  }

  public Double getResidualValue() {
    return residualValue;
  }

  public void setResidualValue(Double residualValue) {
    this.residualValue = residualValue;
  }

  public Double getTotalValue() {
    return totalValue;
  }

  public void setTotalValue(Double totalValue) {
    this.totalValue = totalValue;
  }

  public Float getTvpi() {
    return tvpi;
  }

  public void setTvpi(Float tvpi) {
    this.tvpi = tvpi;
  }

  public Double getTotalCommitted() {
    return totalCommitted;
  }

  public void setTotalCommitted(Double totalCommitted) {
    this.totalCommitted = totalCommitted;
  }

  public Double getNavAL() {
    return navAL;
  }

  public void setNavAL(Double navAL) {
    this.navAL = navAL;
  }

  public Double getRemainingAvailbleForDrowdown() {
    return remainingAvailbleForDrowdown;
  }

  public void setRemainingAvailbleForDrowdown(Double remainingAvailbleForDrowdown) {
    this.remainingAvailbleForDrowdown = remainingAvailbleForDrowdown;
  }

  public Double getInvestedInPortfolioCompanies() {
    return investedInPortfolioCompanies;
  }

  public void setInvestedInPortfolioCompanies(Double investedInPortfolioCompanies) {
    this.investedInPortfolioCompanies = investedInPortfolioCompanies;
  }

  public Double getAdditionalCommitmentToPortfolioCompanies() {
    return additionalCommitmentToPortfolioCompanies;
  }

  public void setAdditionalCommitmentToPortfolioCompanies(
      Double additionalCommitmentToPortfolioCompanies) {
    this.additionalCommitmentToPortfolioCompanies = additionalCommitmentToPortfolioCompanies;
  }

  public Double getTotalInvestedInPortfolioCompanies() {
    return totalInvestedInPortfolioCompanies;
  }

  public void setTotalInvestedInPortfolioCompanies(Double totalInvestedInPortfolioCompanies) {
    this.totalInvestedInPortfolioCompanies = totalInvestedInPortfolioCompanies;
  }

  public Double getNetCapitalContributed() {
    return netCapitalContributed;
  }

  public void setNetCapitalContributed(Double netCapitalContributed) {
    this.netCapitalContributed = netCapitalContributed;
  }

  public Double getAdditionalPlannedForFollowOnInvestments() {
    return additionalPlannedForFollowOnInvestments;
  }

  public void setAdditionalPlannedForFollowOnInvestments(
      Double additionalPlannedForFollowOnInvestments) {
    this.additionalPlannedForFollowOnInvestments = additionalPlannedForFollowOnInvestments;
  }

  public Double getNetOperatingExpenses() {
    return netOperatingExpenses;
  }

  public void setNetOperatingExpenses(Double netOperatingExpenses) {
    this.netOperatingExpenses = netOperatingExpenses;
  }

  public Double getRealizedPortfolioGainsLosses() {
    return realizedPortfolioGainsLosses;
  }

  public void setRealizedPortfolioGainsLosses(Double realizedPortfolioGainsLosses) {
    this.realizedPortfolioGainsLosses = realizedPortfolioGainsLosses;
  }

  public Double getUnrealizedPortfolioGainsLosses() {
    return unrealizedPortfolioGainsLosses;
  }

  public void setUnrealizedPortfolioGainsLosses(Double unrealizedPortfolioGainsLosses) {
    this.unrealizedPortfolioGainsLosses = unrealizedPortfolioGainsLosses;
  }

  public Double getNavPTF() {
    return navPTF;
  }

  public void setNavPTF(Double navPTF) {
    this.navPTF = navPTF;
  }

  public Double getContignementLiabilities() {
    return contignementLiabilities;
  }

  public void setContignementLiabilities(Double contignementLiabilities) {
    this.contignementLiabilities = contignementLiabilities;
  }

  public Long getPermissionLevel() {
    return permissionLevel;
  }

  public void setPermissionLevel(Long permissionLevel) {
    this.permissionLevel = permissionLevel;
  }
}
