package com.africinvest.erp.service.UserManagement;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.userManagement.UserProfileDto;
import com.africinvest.erp.dto.workflow.RoleTitleByUsedWorkflowDto;

import java.util.List;

public interface IUserCompanyProfileService {

  public ResultListWrapper<UserProfileDto> getUserProfileList();

  public ResultListWrapper<CompanyProfileDto> getCompanyProfileList();

  public UserProfileDto saveUserProfile(UserProfileDto dto);

  public CompanyProfileDto saveCompanyProfile(CompanyProfileDto dto);

  public void deleteUserProfile(Long id);

  public void deleteCompanyProfile(Long id);

  public List<RoleTitleByUsedWorkflowDto> getAllJobsTitleValidator();


  public Boolean verifyCompanyProfileExist(Long id);

  public Boolean verifyCompanyProfileNotRelatedToEntities(Long id);
}
