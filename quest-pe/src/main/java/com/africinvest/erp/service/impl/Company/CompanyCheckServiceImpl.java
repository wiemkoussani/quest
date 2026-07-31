package com.africinvest.erp.service.impl.Company;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.RoleMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.repository.commons.EntityJointsValidation;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Company.ICompanyCheckService;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.utils.EntityJointsValidationResult;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyCheckServiceImpl implements ICompanyCheckService {

  private final CompanyRepository companyRepository;

  private final AIUserRepository userRepository;

  private final SessionBean sessionBean;

  private final IUserManagementService userManagementService;

  private final RoleMapper roleMapper;

  private final EntityJointsValidation entityJointsValidation;

  @Override
  public Boolean checkShortNameExistence(String companyShortName) {
    return companyRepository.countByShortName(companyShortName) > 0;
  }

  @Override
  public Boolean checkIsInvestorOrSicarType(String companyShortName, String companyName) {
    return companyRepository.countInvestorCompany(companyShortName, companyName) > 0
        || companyRepository.countCompanyBySicarType(companyShortName, companyName) > 0;
  }

  @Override
  public Map<String, Boolean> checkNameOrShortNameExistence(Object companyNameShortName) {
    LinkedHashMap details = (LinkedHashMap) companyNameShortName;
    Map<String, Boolean> result = new HashMap<>();
    result.put("isDuplicatedName", companyRepository.countByName((String) details.get("name")) > 0);
    result.put("isDuplicatedShortName",
        companyRepository.countByShortName((String) details.get("shortName")) > 0);
    return result;
  }

  @Override
  public Boolean checkNameExistence(String companyName) {
    return companyRepository.countByName(companyName) > 0;
  }


  @Override
  public EntityJointsValidationResult checkDeleteCompanyByCategory(Long companyId) {
    return entityJointsValidation.checkEntityJoints(Company.class, companyId);

  }


  @Override
  public Boolean checkUpdateOperationAccessForCurrentUser(Long companyId) {
    AIUser currentUser = sessionBean.getUser();
    Company company = companyRepository.findById(companyId).orElse(null);
    boolean hasUpdateAccess = false;
    if (userRepository.countByIdAndSuperAdminTrue(currentUser.getId()) > 0) {
      return true;
    }
    if (company.getCompanyOwners() != null && company.getCompanyOwners().contains(currentUser)) {
      return true;
    }
    if (company.getDynamicRoleBasedAccessConfiguration() != null) {
      RoleBasedAccessConfiguration updateConfig = company.getDynamicRoleBasedAccessConfiguration()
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
    roles.stream().forEach(role ->
        authorizedUsers.addAll(
            userManagementService.extractUsersByRole(roleMapper.roleToRoleDto(role))));
    return authorizedUsers.contains(currentUser);
  }

  @Override
  public Boolean checkOwner(Long companyId) {
    Set<String> operations = sessionBean.getUserRolesAndOps().getRoles().stream().map(Role::getOperations).flatMap(Set::stream)
        .map(Operation::getOperation)
        .collect(Collectors.toSet());
    if (operations.contains("ownerUpdateSuperPrivilege")) {
      return true;
    }
    Company company = companyRepository.findById(companyId).orElse(null);
    return company.getCompanyOwners().isEmpty()
        || (company.getCompanyOwners() != null && company.getCompanyOwners()
        .contains(sessionBean.getUser()));
  }

  @Override
  public Boolean checkCompanyIdExistence(String companyId) {
    return companyRepository.countByUniqueIdentifier(companyId) > 0;

  }
}
