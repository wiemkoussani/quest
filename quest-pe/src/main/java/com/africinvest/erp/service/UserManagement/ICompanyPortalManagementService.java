package com.africinvest.erp.service.UserManagement;

import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
import com.africinvest.erp.dto.userManagement.CompanyPortalUserDto;
import com.africinvest.erp.exception.UserNotFoundException;

import java.util.List;

public interface ICompanyPortalManagementService {

  public List<CompanyPortalUserDto> getCompanyUsers();

  public CompanyPortalUserDto getCompanyUserById(Long id);

  public CompanyPortalUserDto addCompanyPortalUser(CompanyPortalUserDto profile);

  public AIUserProfileViewDto getCompanyPortalUser() throws UserNotFoundException;

  void deleteCPUser(Long id);

  boolean validatePortalUsername(String username);
}

