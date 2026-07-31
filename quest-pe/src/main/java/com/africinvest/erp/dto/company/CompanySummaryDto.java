package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
public class CompanySummaryDto {

  private Long id;

  private AfricinvestEntityCategoryEnum category;

  private String name;

  private String shortName;

  private AddressDto fullAddress;

  private String website;

  private ParameterDto companyType;

  private CompanyDealTeamWrapperDto relatedDeal;

  private InvestorDto relatedInvestor;

  private Set<AIUserDto> companyOwners;

  private String phone;

  private List<AfricinvestEntityDto> tags = new ArrayList<AfricinvestEntityDto>();

  private Set<AfricinvestEntityDto> contacts;

  private SubmittedFormDto submittedForm;

  private OfficeDto office;

  private String uniqueIdentifier;
}
