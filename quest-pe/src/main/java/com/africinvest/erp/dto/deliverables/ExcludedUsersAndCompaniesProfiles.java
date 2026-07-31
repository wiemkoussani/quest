package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.userManagement.UserProfileDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExcludedUsersAndCompaniesProfiles {

  private List<CompanyProfileDto> companyProfileDtoList;
  private List<UserProfileDto> userProfileDtoList;

  public ExcludedUsersAndCompaniesProfiles() {
  }

  public ExcludedUsersAndCompaniesProfiles(List<CompanyProfileDto> companyProfileDtoList,
      List<UserProfileDto> userProfileDtoList) {
    this.companyProfileDtoList = companyProfileDtoList;
    this.userProfileDtoList = userProfileDtoList;
  }
}
