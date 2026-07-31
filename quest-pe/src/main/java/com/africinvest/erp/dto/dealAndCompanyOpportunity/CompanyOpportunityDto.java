package com.africinvest.erp.dto.dealAndCompanyOpportunity;

import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.CompanyOpportunityStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CompanyOpportunityDto {

  private Long id;

  private CompanyOpportunityStatusEnum status;

  private AfricinvestEntityCategoryEnum category;

  private String name;

  private String shortName;

  private AddressDto fullAddress;

  private String website;

  private String phone;

  private List<AfricinvestEntityDto> tags;

  private Set<AfricinvestEntityDto> contacts;


  private OfficeDto office;

  private String type;


}

