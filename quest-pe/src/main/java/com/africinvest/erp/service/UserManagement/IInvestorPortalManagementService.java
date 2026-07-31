package com.africinvest.erp.service.UserManagement;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.dto.investor.InvestorPortailLockedDto;
import com.africinvest.erp.dto.userManagement.AIUserPasswordDto;
import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
import com.africinvest.erp.dto.userManagement.InvestorPortalUserDto;
import com.africinvest.erp.exception.ActiveInvestorNotFoundException;
import com.africinvest.erp.exception.PasswordNotMatchedException;
import com.africinvest.erp.exception.UserNotFoundException;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

public interface IInvestorPortalManagementService {

  public InvestorPortalUserDto addInvestorPortalUser(InvestorPortalUserDto profile);

  public List<InvestorPortalUserDto> getInvestorUsers();

  public InvestorPortalUserDto getInvestorUserById(Long id);

  AIUserProfileViewDto getPortalUser() throws UserNotFoundException;

  List<InvestorNameDto> getCurrentPortalUserInvestors();

  InvestorNameDto getActivePortalUserInvestor();

  Map<String, Boolean> checkUniqueInvestor();

  void updateActiveInvestor(InvestorNameDto investor) throws ActiveInvestorNotFoundException;

  AIUserProfileViewDto updatePortalUserProfile(AIUserProfileViewDto profile)
      throws UserNotFoundException;

  @Transactional
  void resetPortalUserPassword(AIUserPasswordDto passwordDto)
      throws UserNotFoundException, PasswordNotMatchedException;

  void deleteIPUser(Long id);

  void lockIPUser(InvestorPortailLockedDto profile) throws UserNotFoundException;

  void sendNewCredentials(InvestorPortalUserDto profile);

  @Transactional
  ResultListWrapper<InvestorPortalUserDto> getIPUserPage(PageRequest pageRequest,
      SpecificationConfig specificationConfig);
}


