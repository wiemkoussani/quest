package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;

public class FundRaisingSpecification implements FilterSpecification<FundRaising> {

  List<Long> funds;
  List<Parameter> status;
  List<Long> investors;
  List<Long> investorVehicles;
  List<Parameter> temperature;

  public FundRaisingSpecification(List<Long> funds, List<Parameter> status, List<Long> investors, List<Long> investorVehicles,
      List<Parameter> temperature) {
    this.funds = funds;
    this.status = status;
    this.investors = investors;
    this.temperature = temperature;
    this.investorVehicles = investorVehicles;
  }

  public FundRaisingSpecification(List<Parameter> status) {
    this.status = status;
    this.investorVehicles = new ArrayList<>();
    this.investors = new ArrayList<>();
    this.temperature = new ArrayList<>();
    this.funds = new ArrayList<>();
  }

  @Override
  public Predicate toFilterPredicate(Root<FundRaising> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (!funds.isEmpty()) {
      Join<FundRaising, Fund> fundName = root.join("fundName");
      predicateList.add(fundName.get("id").in(funds));
    }
    if (!status.isEmpty()) {
      Join<FundRaising, Parameter> type = root.join("fundRaisingStatus");
      List<Long> statusIds = status.stream().map(Parameter::getId).toList();
      predicateList.add(type.get("id").in(statusIds));
    }
    if (!temperature.isEmpty()) {
      Join<FundRaising, Parameter> type = root.join("temperature");
      List<Long> temperatureIds = temperature.stream().map(Parameter::getId).toList();
      predicateList.add(type.get("id").in(temperatureIds));
    }
    if (!investors.isEmpty()) {
      Join<FundRaising, Investor> investor = root.join("investor");
      predicateList.add(investor.get("id").in(investors));
    }
    if (!investorVehicles.isEmpty()) {
      Join<FundRaising, InvestorVehicle> investorVehicle = root.join("investorVehicle");
      predicateList.add(investorVehicle.get("id").in(investorVehicles));
    }

    return builder.and(predicateList.toArray(new Predicate[0]));
  }

}
