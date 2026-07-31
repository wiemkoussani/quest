package com.africinvest.erp.service.UserManagement;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.userManagement.*;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.exception.ValidationUsernameException;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;

public interface IUserManagementService {

  public AIUserProfileViewDto getUser(Principal principal) throws UserNotFoundException;

  AIUserDto getCurrentUser(Principal principal) throws UserNotFoundException;

  public AIUserListViewDto getUser(Long id) throws UserNotFoundException;

  AfricinvestEntityDto getUserById(long id);

  public AIUserProfileViewDto updateProfile(Principal principal, AIUserProfileViewDto profile)
      throws UserNotFoundException;

  public ResultListWrapper<AIUserListViewDto> getUserList(int pageNumber, int itemPerPage);

  public AIUserProfileViewDto addUser(AIUserProfileViewDto profile)
      throws ValidationUsernameException;

  public void disableUser(List<AIUserListViewDto> UsersToDisable) throws UserNotFoundException;

  public List<AIUserListViewDto> getUsers();

  public Map<String, Boolean> verifyUserExistence(Long id);

  public void deleteUser(Long id);

  public AIUserConfigurationDto getUserConfiguration(Principal principal)
      throws UserNotFoundException;

  public List<AIUser> extractUsersByRole(RoleDto roleDto);

  public ResultListWrapper<AIUserLogInfoDto> getUserLogInfo(Long userId, int page, int itemPerPage);

  public ResultListWrapper<AIUserListViewDto> getUserPage(PageRequest pageRequest,
      SpecificationConfig specificationConfig);

  String getClient();

  List<AIUserDto> getAllActiveUsers();

  Boolean isMultipleSubSidiary();

//  @Transactional
//  AIUserProfileViewDto addOktaUser(AIUserProfileViewDto profile);
}
