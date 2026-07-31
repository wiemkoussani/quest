package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


public class CompanyOverviewDto {

  private Long id;
  private String name;
  private String Shortname;
  private AfricinvestEntityDto parentGroup;
  private LocationDto country;
  private List<LocationDto> countriesOfOperations;
  private List<GICSDto> sectors;
  private CompanyDynamicStatusEnum status;
  private String website;
  private String auditors;
  private Date investmentDate;
  private String BusinessDescription;

  public CompanyOverviewDto() {
    this.countriesOfOperations = new ArrayList<LocationDto>();
    this.sectors = new ArrayList<GICSDto>();
    this.BusinessDescription = "";
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getShortname() {
    return Shortname;
  }

  public void setShortname(String shortname) {
    Shortname = shortname;
  }

  public AfricinvestEntityDto getParentGroup() {
    return parentGroup;
  }

  public void setParentGroup(AfricinvestEntityDto parentGroup) {
    this.parentGroup = parentGroup;
  }

  public LocationDto getCountry() {
    return country;
  }

  public void setCountry(LocationDto country) {
    this.country = country;
  }

  public List<LocationDto> getCountriesOfOperations() {
    return countriesOfOperations;
  }

  public void setCountriesOfOperations(List<LocationDto> countriesOfOperations) {
    this.countriesOfOperations = countriesOfOperations;
  }

  public List<GICSDto> getSectors() {
    return sectors;
  }

  public void setSectors(List<GICSDto> sectors) {
    this.sectors = sectors;
  }

  public CompanyDynamicStatusEnum getStatus() {
    return status;
  }

  public void setStatus(CompanyDynamicStatusEnum status) {
    this.status = status;
  }

  public String getWebsite() {
    return website;
  }

  public void setWebsite(String website) {
    this.website = website;
  }

  public String getAuditors() {
    return auditors;
  }

  public void setAuditors(String auditors) {
    this.auditors = auditors;
  }

  public Date getInvestmentDate() {
    return investmentDate;
  }

  public void setInvestmentDate(Date investmentDate) {
    this.investmentDate = investmentDate;
  }

  public String getBusinessDescription() {
    return BusinessDescription;
  }

  public void setBusinessDescription(String businessDescription) {
    BusinessDescription = businessDescription;
  }
}
