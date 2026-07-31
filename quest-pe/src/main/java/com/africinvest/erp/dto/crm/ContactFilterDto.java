package com.africinvest.erp.dto.crm;

import com.africinvest.erp.dto.dynmicLink.DynamicCategoryDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactFilterDto {

  private List<AfricinvestEntityDto> employedBy;

  private String firstName;

  private String lastName;

  private List<LocationDto> locations;

  private List<AfricinvestEntityDto> relatedTo;

  private List<AfricinvestEntityDto> tags;

  private List<ParameterDto> types;

  private List<OfficeDto> officesInCharge;

  private List<ParameterDto> jobTitles;

  /** Funds whose team members’ contacts should be included in the filter */
  private List<AfricinvestEntityDto> linkedTo;

  /** this field is ignored in the filter **/
  private List<AfricinvestEntityDto> relatedCompanyInvestor;

  private Long ruleId;

  private boolean applyAccessRights = true;

  /** Filters contacts that have the specified DynamicCategoryDto.category, either via static categories or dynamic links */
  private List<DynamicCategoryDto> categories;

  private boolean investorContacts;

  private String otherJobTitle;

  /** Company IDs to filter contacts who are main contacts of these companies */
  private List<Long> mainContactsByCompanies;

  public ContactFilterDto() {
    this.employedBy = new ArrayList<AfricinvestEntityDto>();
    this.locations = new ArrayList<LocationDto>();
    this.relatedTo = new ArrayList<AfricinvestEntityDto>();
    this.relatedCompanyInvestor = new ArrayList<AfricinvestEntityDto>();
    this.types = new ArrayList<ParameterDto>();
    this.tags = new ArrayList<AfricinvestEntityDto>();
    this.categories = new ArrayList<DynamicCategoryDto>();
    this.officesInCharge = new ArrayList<OfficeDto>();
    this.jobTitles = new ArrayList<ParameterDto>();
    this.linkedTo = new ArrayList<>();
    this.mainContactsByCompanies = new ArrayList<>();
  }
}
