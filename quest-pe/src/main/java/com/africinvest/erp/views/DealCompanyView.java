package com.africinvest.erp.views;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.enumerations.CompanyStatusEnum;
import com.africinvest.erp.views.DealView.AddressView;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.EntityViewInheritance;
import com.blazebit.persistence.view.IdMapping;
import com.blazebit.persistence.view.Mapping;
import java.util.Date;
import java.util.List;

@EntityView(Company.class)
public interface DealCompanyView {

  ParameterView getAfricinvestSector();

  AddressView getFullAddress();

  List<GICSView> getCompanySector();

  List<CompanyOpportunityView> getCompanyOpportunities();

  OfficeView getOffice();

  AfricinvestEntityEnumType getEntityType();

  String getEntitySubType();

  @IdMapping
  Long getId();

  boolean isActive();

  String getAddress();

  String getAlias();

  Integer getAsOfYear();

  String getAnticipatedOwnership();

  String getBusinessDescription();

  AfricinvestEntityCategoryEnum getCategory();

  CompanyStatusEnum getCompanyStatus();

  Date getDateOfStartOfActivity();

  Integer getYearOfStartOfActivity();

  Date getInvestmentDate();

  Date getExitValoDate();

  Double getEbitda();

  Double getEquity();

  Boolean isFemaleLed();

  Date getIdentificationDate();

  Integer getIdentificationYear();

  Date getIncorporationDate();

  String getOtherLegalForm();

  Double getNetIncome();

  Double getNetEquity();

  String getName();

  String getDropboxLink();

  String getShortName();

  String getPhone();

  List<GICSView> getSectors();

  List<GICSParticipationView> getSectorsParticipation();

  Double getTurnover();

  Double getTotalAssets();

  Long getTotalNumberOfShares();

  Boolean isYouthLed();

  String getWebsite();

  String getShareholdingText();

  Long getNumberOfEmployees();

  Double getNetDebt();

  Double getEquityCapitalAtTheBoardOfTheDirector();

  Double getNumberOfBoardSeats();

  Date getExpectedInvestmentDate();

  Double getShareholdingPercentage();

  CompanyDynamicStatusEnum getDynamicCompanyStatus();

  String getDescription();

  String getSmeMfi();

  boolean isConfidential();

  Boolean isHoldingCompany();

  Boolean isSubsidiaryOfHoldingCompany();

  String getHoldingCompanyLicenceType();

  Double getRevenue();

  Double getSalaries();

  Date getClosingDate();

  Boolean isClosingDateDisabled();

  Boolean isAuditField();

  String getRib();

  String getUniqueIdentifier();

  Date getIssuanceDate();

  Long getPredominantPrimarySectorId();

  Long getPredominantSecondarySectorId();

  boolean isHasGrant();

}

