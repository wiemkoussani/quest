package com.africinvest.erp.dto.investor;

import java.util.Date;

public class InvestorCashflowScheduleItem {

  private String drawdownName;

  private String drawdownSubTypeName;

  private String drawdownSubTypeCategory;

  private Date date;

  private double overallAmount;

  private double contribution;

  private double recDistribution;

  private double nonRecDistribution;

  private double equalization;

  private double nav;

  private double sumOfContributions;

  private double sumOfNonRecDistributions;

  private double sumOfNav;

  private Double effectiveIRR;

  private Double dpi;

  private double netProceds;

  private boolean carriedInterestEligibility;

  private double cbm;

  private double cashflowToOvercomeHR;

  private double totalCarriedInterest;

  private double CfToInvestor;

  private double npv;

  private Float fv;

  private double cbmPercentage;

  private Date cfciDate;

  public String getDrawdownName() {
    return drawdownName;
  }

  public void setDrawdownName(String drawdownName) {
    this.drawdownName = drawdownName;
  }

  public String getDrawdownSubTypeName() {
    return drawdownSubTypeName;
  }

  public void setDrawdownSubTypeName(String drawdownSubTypeName) {
    this.drawdownSubTypeName = drawdownSubTypeName;
  }

  public String getDrawdownSubTypeCategory() {
    return drawdownSubTypeCategory;
  }

  public void setDrawdownSubTypeCategory(String drawdownSubTypeCategory) {
    this.drawdownSubTypeCategory = drawdownSubTypeCategory;
  }

  public Date getDate() {
    return date;
  }

  public void setDate(Date date) {
    this.date = date;
  }

  public double getOverallAmount() {
    return overallAmount;
  }

  public void setOverallAmount(double overallAmount) {
    this.overallAmount = overallAmount;
  }

  public double getContribution() {
    return contribution;
  }

  public void setContribution(double contribution) {
    this.contribution = contribution;
  }

  public double getRecDistribution() {
    return recDistribution;
  }

  public void setRecDistribution(double recDistribution) {
    this.recDistribution = recDistribution;
  }

  public double getNonRecDistribution() {
    return nonRecDistribution;
  }

  public void setNonRecDistribution(double nonRecDistribution) {
    this.nonRecDistribution = nonRecDistribution;
  }

  public double getEqualization() {
    return equalization;
  }

  public void setEqualization(double equalization) {
    this.equalization = equalization;
  }

  public double getNav() {
    return nav;
  }

  public void setNav(double nav) {
    this.nav = nav;
  }

  public double getSumOfContributions() {
    return sumOfContributions;
  }

  public void setSumOfContributions(double sumOfContributions) {
    this.sumOfContributions = sumOfContributions;
  }

  public double getSumOfNonRecDistributions() {
    return sumOfNonRecDistributions;
  }

  public void setSumOfNonRecDistributions(double sumOfNonRecDistributions) {
    this.sumOfNonRecDistributions = sumOfNonRecDistributions;
  }

  public double getSumOfNav() {
    return sumOfNav;
  }

  public void setSumOfNav(double sumOfNav) {
    this.sumOfNav = sumOfNav;
  }

  public Double getEffectiveIRR() {
    return effectiveIRR;
  }

  public void setEffectiveIRR(Double effectiveIRR) {
    this.effectiveIRR = effectiveIRR;
  }

  public Double getDpi() {
    return dpi;
  }

  public void setDpi(Double dpiToDate) {
    this.dpi = dpiToDate;
  }

  public double getNetProceds() {
    return netProceds;
  }

  public void setNetProceds(double netProceds) {
    this.netProceds = netProceds;
  }

  public boolean isCarriedInterestEligibility() {
    return carriedInterestEligibility;
  }

  public void setCarriedInterestEligibility(boolean carriedInterestEligibility) {
    this.carriedInterestEligibility = carriedInterestEligibility;
  }

  public double getCbm() {
    return cbm;
  }

  public void setCbm(double cbm) {
    this.cbm = cbm;
  }

  public double getCashflowToOvercomeHR() {
    return cashflowToOvercomeHR;
  }

  public void setCashflowToOvercomeHR(double cashflowToOvercomeHR) {
    this.cashflowToOvercomeHR = cashflowToOvercomeHR;
  }

  public double getTotalCarriedInterest() {
    return totalCarriedInterest;
  }

  public void setTotalCarriedInterest(double totalCarriedInterest) {
    this.totalCarriedInterest = totalCarriedInterest;
  }

  public double getCfToInvestor() {
    return CfToInvestor;
  }

  public void setCfToInvestor(double cfToInvestor) {
    CfToInvestor = cfToInvestor;
  }

  public double getNpv() {
    return npv;
  }

  public void setNpv(double npv) {
    this.npv = npv;
  }

  public Float getFv() {
    return fv;
  }

  public void setFv(Float fv) {
    this.fv = fv;
  }

  public double getCbmPercentage() {
    return cbmPercentage;
  }

  public void setCbmPercentage(double cbmPercentage) {
    this.cbmPercentage = cbmPercentage;
  }

  public Date getCfciDate() {
    return cfciDate;
  }

  public void setCfciDate(Date cfciDate) {
    this.cfciDate = cfciDate;
  }
}
