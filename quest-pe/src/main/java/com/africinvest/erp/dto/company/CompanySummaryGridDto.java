package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import java.util.Date;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CompanySummaryGridDto {

  private Long id;

  private AfricinvestEntityCategoryEnum category;

  private String name;

  private String shortName;

  private AddressDto fullAddress;

  private ParameterDto companyType;

  private AfricinvestEntityDto relatedInvestor;

  private Set<AIUserDto> companyOwners;
  
  private String rib;

  private String uniqueIdentifier;

  private Date issuanceDate;
}
