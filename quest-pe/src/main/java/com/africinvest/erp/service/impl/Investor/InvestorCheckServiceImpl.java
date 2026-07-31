package com.africinvest.erp.service.impl.Investor;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.RoleMapper;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Investor.IInvestorCheckService;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InvestorCheckServiceImpl implements IInvestorCheckService {


  private final InvestorRepository investorRepository;

  private final FundShareholdingRepository shareholdersRepository;

  private final IUserManagementService userManagementService;

  private final SessionBean sessionBean;

  private final AIUserRepository userRepository;

  private final RoleMapper roleMapper;

  private final InvestorVehicleRepository investorVehicleRepository;


  @Override
  public Map<String, Boolean> verifyShareholdingVehicleExistence(Long vehicleId) {
    Map<String, Boolean> result = new HashMap<>();
    result.put("exist", shareholdersRepository.countShareholdersByVehicle(vehicleId) > 0);
    return result;
  }

  @Override
  public Boolean checkUpdateOperationAccessForCurrentUser(Long investorId) {
    AIUser currentUser = sessionBean.getUser();
    Investor investor = investorRepository.findById(investorId).orElse(null);
    boolean hasUpdateAccess = false;
    if (userRepository.countByIdAndSuperAdminTrue(currentUser.getId()) > 0) {
      return true;
    }
    if (investor.getInvestorOwners() != null && investor.getInvestorOwners().contains(currentUser)) {
      return true;
    }
    if (investor.getDynamicRoleBasedAccessConfiguration() != null) {
      RoleBasedAccessConfiguration updateConfig = investor.getDynamicRoleBasedAccessConfiguration()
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
            userManagementService.extractUsersByRole(roleMapper.roleToRoleDto(role))));
    return authorizedUsers.contains(currentUser);
  }


  @Override
  public Boolean isInvestorOwnerUpdatable(Long investorId) {
    Set<String> operations = sessionBean.getUserRolesAndOps().getRoles().stream().map(Role::getOperations).flatMap(Set::stream)
        .map(Operation::getOperation)
        .collect(Collectors.toSet());
    if (operations.contains("ownerUpdateSuperPrivilege")) {
      return true;
    }
    InvestorVehicle vehicle = investorVehicleRepository.findById(investorId).orElse(null);
    if (vehicle != null) {
      return vehicle.getOwners().isEmpty()
          || (vehicle.getOwners() != null && vehicle.getOwners()
          .contains(sessionBean.getUser()));
    }

    Investor investor = investorRepository.findById(investorId).orElse(null);
    return investor.getInvestorOwners().isEmpty()
        || (investor.getInvestorOwners() != null && investor.getInvestorOwners()
        .contains(sessionBean.getUser()));
  }

  @Override
  public Boolean checkShortNameExistence(String companyShortName) {
    return investorRepository.countByShortName(companyShortName) > 0;
  }

  @Override
  public Boolean checkInstitutionExistence(String instituionName) {
    return investorRepository.countByInstitutionName(instituionName) > 0;
  }

  @Override
  public Boolean checkInvestorNameExistence(String name) {
    return investorRepository.countByName(name) > 0;
  }

  @Override
  public Boolean verifyInvestorEntityExistence(Long id) {
    return investorRepository.verifyInvestorEntityExistence(id) > 0;
  }

}
