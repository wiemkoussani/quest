package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.RoleMapper;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Fund.IFundCheckService;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FundCheckServiceImpl implements IFundCheckService {


  private final FundRepository fundRepository;
  private final SessionBean sessionBean;
  private final RoleMapper roleMapper;
  private final AIUserRepository userRepository;
  private final IUserManagementService userManagementService;


  @Override
  public Boolean checkFundExistance(Long fundId) {
    return fundRepository.existsById(fundId);
  }

  @Override
  public Boolean isFundOwnerUpdatable(Long fundId) {
    Set<String> operations = sessionBean.getUserRolesAndOps().getRoles().stream().map(Role::getOperations).flatMap(Set::stream)
        .map(Operation::getOperation)
        .collect(Collectors.toSet());
    if (operations.contains("ownerUpdateSuperPrivilege")) {
      return true;
    }

    Fund fund = fundRepository.findById(fundId).orElse(null);
    return fund.getFundOwners().isEmpty()
        || (fund.getFundOwners() != null && fund.getFundOwners().contains(sessionBean.getUser()));
  }

  @Override
  public Boolean checkUpdateOperationAccessForCurrentUser(Long fundId) {
    AIUser currentUser = sessionBean.getUser();
    Fund fund = fundRepository.findById(fundId).orElse(null);
    boolean hasUpdateAccess = false;
    if (userRepository.countByIdAndSuperAdminTrue(currentUser.getId()) > 0) {
      return true;
    }
    if (fund.getFundOwners() != null && fund.getFundOwners().contains(currentUser)) {
      return true;
    }
    if (fund.getDynamicRoleBasedAccessConfiguration() != null) {
      RoleBasedAccessConfiguration updateConfig = fund.getDynamicRoleBasedAccessConfiguration()
          .getRoleBasedAccessConfiguration().stream()
          .filter(config -> config.getOperation().equals(OperationTypeEnum.UPDATE)).findFirst()
          .orElse(null);
      if (updateConfig != null) {
        hasUpdateAccess = !updateConfig.getBlackListUsers().contains(currentUser)
            && (updateConfig.getWhiteListUsers().contains(currentUser) || this
            .currentUserMemberOfAuthorizedUsersByRoles(updateConfig.getRoles(), currentUser));
      }
    }
    return hasUpdateAccess;
  }

  private boolean currentUserMemberOfAuthorizedUsersByRoles(List<Role> roles, AIUser currentUser) {
    List<AIUser> authorizedUsers = new ArrayList<>();
    roles.forEach(role ->
        authorizedUsers.addAll(
            userManagementService.extractUsersByRole(roleMapper.roleToRoleDto(role)))
    );
    return authorizedUsers.contains(currentUser);
  }

  @Override
  public Boolean checkShortNameExistence(String shortName) {
    return fundRepository.countByShortName(shortName) > 0;
  }

  @Override
  public Boolean checkNameExistence(String name) {
    return fundRepository.countByName(name) > 0;
  }
}
