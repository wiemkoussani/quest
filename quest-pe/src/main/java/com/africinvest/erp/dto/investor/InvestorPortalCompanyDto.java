package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealGridDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorPortalCompanyDto {

  private String address;

  private AfricinvestEntityDto auditors;

  private String businessDescription;

  private LocationDto country;

  private List<LocationDto> countriesOfOperations;

  private Long dateOfStartOfActivity;

  private List<DealGridDto> deals;

  private ParameterDto eAndgCategory;

  private Long id;

  private Long identificationDate;

  private Long incorporationDate;

  private ParameterDto legalForm;

  private ParameterDto monitoringCategory;

  private String name;

  private OfficeDto office;

  private AfricinvestEntityDto parentGroup;

  private List<GICSDto> sectors;

  private CompanyDynamicStatusEnum status;

  private String shortName;

  private String alias;

  private String website;

  public InvestorPortalCompanyDto() {
    this.deals = new ArrayList<DealGridDto>();
    this.sectors = new ArrayList<GICSDto>();
  }
}