package com.africinvest.erp.converters.mappers.services;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.repository.commons.GICSRepository;
import com.africinvest.erp.repository.commons.LocationRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.parameter.OfficeRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReportingFilterMapperService {

  @Autowired
  private CompanyRepository companyRepository;
  @Autowired
  private LocationRepository locationRepository;
  @Autowired
  private GICSRepository gicsRepository;
  @Autowired
  private OperationRepository operationRepository;
  @Autowired
  private OfficeRepository officeRepository;
  @Autowired
  private StatusRepository statusRepository;
  @Autowired
  private InvestorRepository investorRepository;
  @Autowired
  private ParameterRepository parameterRepository;
  @Autowired
  private FundRepository fundRepository;

  @Named("getFundsByIds")
  public List<Fund> getFundsByIds(List<Long> fundIdList) {
    return fundIdList.isEmpty() ? new ArrayList<>() : (List<Fund>) this.fundRepository.findAllById(fundIdList);
  }

  @Named("getCompaniesByIds")
  public List<Company> getCompaniesByIds(List<Long> companyIdList) {
    return companyIdList.isEmpty() ? new ArrayList<>() : (List<Company>) this.companyRepository.findAllById(companyIdList);
  }

  @Named("getLocationsByIds")
  public List<Location> getLocationsByIds(List<Long> locationIdList) {
    return locationIdList.isEmpty() ? new ArrayList<>() : (List<Location>) this.locationRepository.findAllById(locationIdList);
  }

  @Named("getGicsByIds")
  public List<GICS> getGicsByIds(List<Long> gicsIdList) {
    return gicsIdList.isEmpty() ? new ArrayList<>() : (List<GICS>) this.gicsRepository.findAllById(gicsIdList);
  }

  @Named("getOperationsByIds")
  public List<Operation> getOperationsByIds(List<Long> operationsIdList) {
    return operationsIdList.isEmpty() ? new ArrayList<>() : (List<Operation>) this.operationRepository.findAllById(operationsIdList.stream().map(Math::toIntExact).toList());
  }

  @Named("getOfficesByIds")
  public List<Office> getOfficesByIds(List<Long> officeIdList) {
    return officeIdList.isEmpty() ? new ArrayList<>() : (List<Office>) this.officeRepository.findAllById(officeIdList);
  }

  @Named("getStatusByLabels")
  public List<Status> getStatusByIds(List<String> statusLabelList) {
    List<Status> statues = new ArrayList<>();
    for (String label : statusLabelList) {
      statusRepository.findAllByLabel(label).ifPresent(statusList -> statues.add(statusList.get(0)));
    }
    return statues;
  }

  @Named("getParametersByValues")
  public List<Parameter> getParametersByValues(List<String> parametersValuesList) {
    List<Parameter> parameters = new ArrayList<>();
    for (String value : parametersValuesList) {
      parameterRepository.findAllByValue(value).ifPresent(parameterList -> parameters.add(parameterList.get(0)));
    }
    return parameters;
  }

  @Named("getInvestorsByIds")
  public List<Investor> getInvestorsByIds(List<Long> investorsIdList) {
    return investorsIdList.isEmpty() ? new ArrayList<>() : (List<Investor>) this.investorRepository.findAllById(investorsIdList);
  }

  @Named("getFundsIdList")
  public List<Long> getFundsIdList(List<Fund> fundList) {
    return fundList.isEmpty() ? new ArrayList<>() : fundList.stream().map(Fund::getId).toList();
  }

  @Named("getCompaniesIdList")
  public List<Long> getCompaniesIdList(List<Company> companyList) {
    return companyList.isEmpty() ? new ArrayList<>() : companyList.stream().map(Company::getId).toList();
  }

  @Named("getLocationsIdList")
  public List<Long> getLocationsIdList(List<Location> locationList) {
    return locationList.isEmpty() ? new ArrayList<>() : locationList.stream().map(Location::getId).toList();
  }

  @Named("getGicsIdList")
  public List<Long> getGicsIdList(List<GICS> gicsList) {
    return gicsList.isEmpty() ? new ArrayList<>() : gicsList.stream().map(GICS::getId).toList();
  }

  @Named("getOperationsIdList")
  public List<Long> getOperationsIdList(List<Operation> operationList) {
    return operationList.isEmpty() ? new ArrayList<>() : operationList.stream().map(operation -> Long.valueOf(operation.getId())).toList();
  }

  @Named("getOfficesIdList")
  public List<Long> getOfficesIdList(List<Office> officeList) {
    return officeList.isEmpty() ? new ArrayList<>() : officeList.stream().map(Office::getId).toList();
  }

  @Named("getStatusLabelsList")
  public List<String> getStatusLabelList(List<Status> statusList) {
    return statusList.isEmpty() ? new ArrayList<>() : statusList.stream().map(Status::getLabel).toList();
  }

  @Named("getParametersValueList")
  public List<String> getParametersValueList(List<Parameter> parameterList) {
    return parameterList.isEmpty() ? new ArrayList<>() : parameterList.stream().map(Parameter::getValue).toList();
  }

  @Named("getInvestorsIdList")
  public List<Long> getInvestorsIdList(List<Investor> investorList) {
    return investorList.isEmpty() ? new ArrayList<>() : investorList.stream().map(Investor::getId).toList();
  }
}
