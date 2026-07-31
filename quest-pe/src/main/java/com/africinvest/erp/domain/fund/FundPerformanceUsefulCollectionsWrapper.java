package com.africinvest.erp.domain.fund;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.investor.Investor;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

public class FundPerformanceUsefulCollectionsWrapper {

  private Vector<PartialCashflow> allCashflows;
  private Vector<PartialCashflow> investorCashflows;
  private ConcurrentHashMap<Investor, PartialCashflow> residualInvestorCashflowMap;
  private ConcurrentHashMap<Company, PartialCashflow> valuationEquityCashFlowMap;
  private ConcurrentHashMap<Company, PartialCashflow> valuationDebtCashFlowMap;
  private ConcurrentHashMap<Company, PartialCashflow> valuationEquityCashFlowFcyMap;
  private ConcurrentHashMap<Company, PartialCashflow> valuationDebtCashFlowFcyMap;

  public FundPerformanceUsefulCollectionsWrapper() {
    allCashflows = new Vector<PartialCashflow>();
    investorCashflows = new Vector<PartialCashflow>();
    residualInvestorCashflowMap = new ConcurrentHashMap<>();
    valuationEquityCashFlowMap = new ConcurrentHashMap<>();
    valuationDebtCashFlowMap = new ConcurrentHashMap<>();
    valuationEquityCashFlowFcyMap = new ConcurrentHashMap<>();
    valuationDebtCashFlowFcyMap = new ConcurrentHashMap<>();
  }

  public void putInResidualInvestorCashflowMap(Investor investor, PartialCashflow partialCashflow) {
    this.residualInvestorCashflowMap.put(investor, partialCashflow);
  }

  public void putInValuationEquityCashFlowMap(Company company, PartialCashflow partialCashflow) {
    this.valuationEquityCashFlowMap.put(company, partialCashflow);
  }

  public void putInValuationDebtCashFlowMap(Company company, PartialCashflow partialCashflow) {
    this.valuationDebtCashFlowMap.put(company, partialCashflow);
  }

  public void putInValuationEquityCashFlowFcyMap(Company company, PartialCashflow partialCashflow) {
    this.valuationEquityCashFlowFcyMap.put(company, partialCashflow);
  }

  public void putInValuationDebtCashFlowFcyMap(Company company, PartialCashflow partialCashflow) {
    this.valuationDebtCashFlowFcyMap.put(company, partialCashflow);
  }

  public void addToAllCashflows(PartialCashflow partialCashflow) {
    allCashflows.add(partialCashflow);
  }

  public void addToInvestorCashflows(PartialCashflow partialCashflow) {
    investorCashflows.add(partialCashflow);
  }

  public PartialCashflow getFromResidualInvestorCashflowMap(Investor investor) {
    return residualInvestorCashflowMap.get(investor);
  }

  public PartialCashflow getFromValuationEquityCashFlowMap(Company company) {
    return valuationEquityCashFlowMap.get(company);
  }

  public PartialCashflow getFromValuationDebtCashFlowMap(Company company) {
    return valuationDebtCashFlowMap.get(company);
  }

  public PartialCashflow getFromValuationEquityCashFlowFcyMap(Company company) {
    return valuationEquityCashFlowFcyMap.get(company);
  }

  public PartialCashflow getFromValuationDebtCashFlowFcyMap(Company company) {
    return valuationDebtCashFlowFcyMap.get(company);
  }

  public void addAllToInvestorCashflows(Collection<PartialCashflow> partialCashflows) {
    investorCashflows.addAll(partialCashflows);
  }

  public void addAllToAllCashflows(Collection<PartialCashflow> partialCashflows) {
    allCashflows.addAll(partialCashflows);
  }

  public Collection<PartialCashflow> getValuationEquityCashFlowMapValues() {
    return valuationEquityCashFlowMap.values();
  }

  public Collection<PartialCashflow> getValuationDebtCashFlowMapValues() {
    return valuationDebtCashFlowMap.values();
  }

  public Collection<PartialCashflow> getResidualInvestorCashflowMapValues() {
    return residualInvestorCashflowMap.values();
  }

  public void sortAllCashflows(Comparator<PartialCashflow> partialCashflowComparator) {
    Collections.sort(allCashflows, partialCashflowComparator);
  }

  public void sortInvestorCashflows(Comparator<PartialCashflow> partialCashflowComparator) {
    Collections.sort(investorCashflows, partialCashflowComparator);
  }

  public Vector<PartialCashflow> getAllCashflows() {
    return allCashflows;
  }

  public Vector<PartialCashflow> getInvestorCashflows() {
    return investorCashflows;
  }

}
