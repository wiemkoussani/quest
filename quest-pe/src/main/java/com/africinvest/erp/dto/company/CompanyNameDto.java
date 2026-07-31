package com.africinvest.erp.dto.company;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyNameDto {

  private Long id;

  private String name;

  private String shortName;

  private String alias;

  private String sector;

  private LocationDto country;

  private CompanyDynamicStatusEnum status;

  private ParameterDto type;

  private Long companyLogoId;

  public CompanyNameDto(Long id, CompanyDynamicStatusEnum status) {
    this.id = id;
    this.status = status;
  }

  public CompanyNameDto() {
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

  public String getAlias() {
    return alias;
  }

  public void setAlias(String alias) {
    this.alias = alias;
  }

  public String getShortName() {
    return shortName;
  }

  public void setShortName(String shortName) {
    this.shortName = shortName;
  }

  public CompanyDynamicStatusEnum getStatus() {
    return status;
  }

  public void setStatus(CompanyDynamicStatusEnum status) {
    this.status = status;
  }

  public String getSector() {
    return sector;
  }

  public void setSector(String sector) {
    this.sector = sector;
  }

  public LocationDto getCountry() {
    return country;
  }

  public void setCountry(LocationDto country) {
    this.country = country;
  }
}
