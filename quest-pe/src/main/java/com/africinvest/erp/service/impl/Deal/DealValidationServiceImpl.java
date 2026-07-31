package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.RoleMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.deal.DealNameCheckDto;
import com.africinvest.erp.enumerations.DealViewVisibility;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Deal.IDealValidationService;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealValidationServiceImpl implements IDealValidationService {


  private static final String VIEW_OVERVIEW_OPERATION = "viewOverview";
  private static final String VIEW_ALL_DETAILS_OPERATION = "viewAllDetails";
  private final CompanyRepository companyRepository;
  private final DealRepository dealRepository;
  private final IUserManagementService userManagementService;
  private final AIUserRepository userRepository;
  private final SessionBean sessionBean;
  private final RoleMapper roleMapper;

  @Override
  public Map<String, Boolean> verifyDealAndCompanyExistence(Long dealId, Long companyId) {
    Map<String, Boolean> result = new HashMap<>();
    String verificationDeal = dealRepository.dealExistence(dealId);
    String verificationCompany = companyRepository.companyExistence(companyId);
    result.put("exist", (verificationDeal.equals("1") && verificationCompany.equals("1")));
    return result;
  }

  private Long dealCountByUniqueIdentifier(DealNameCheckDto dealNameCheckDto) {
    Long dealCountByUniqueIdentifier = 0L;
    if (dealNameCheckDto.getUniqueIdentifier() != null && !dealNameCheckDto.getUniqueIdentifier().isEmpty()) {
      Long dealFstInvesmentCountByUniqueIdentifier = dealRepository.countDealByFundIdAndCompanyUniqueIdentifier(
          dealNameCheckDto.getFirstInvestmentId(),
          dealNameCheckDto.getUniqueIdentifier());
      Long dealScdInvesmentCountByUniqueIdentifier = dealRepository.countDealByScdFundIdAndCompanyUniqueIdentifier(
          dealNameCheckDto.getSecondInvestmentId(),
          dealNameCheckDto.getUniqueIdentifier());

      if (dealNameCheckDto.getIsCoInvestment()) {
        dealFstInvesmentCountByUniqueIdentifier += dealRepository.countDealByFundIdAndCompanyUniqueIdentifier(
            dealNameCheckDto.getSecondInvestmentId(),
            dealNameCheckDto.getUniqueIdentifier());
        dealScdInvesmentCountByUniqueIdentifier += dealRepository.countDealByScdFundIdAndCompanyUniqueIdentifier(
            dealNameCheckDto.getSecondInvestmentId(),
            dealNameCheckDto.getUniqueIdentifier());
      }
      dealCountByUniqueIdentifier = dealFstInvesmentCountByUniqueIdentifier + dealScdInvesmentCountByUniqueIdentifier;
    }
    return dealCountByUniqueIdentifier;
  }

  @Override
  public Boolean checkDealNameExistence(DealNameCheckDto dealNameCheckDto) {
    Long dealCount;

    Long dealFstInvesmentCount = dealRepository.countDealByFundIdAndCompanyShortName(
        dealNameCheckDto.getFirstInvestmentId(),
        dealNameCheckDto.getShortName());
    Long dealScdInvesmentCount = dealRepository.countDealByScdFundIdAndCompanyShortName(
        dealNameCheckDto.getFirstInvestmentId(),
        dealNameCheckDto.getShortName());
    if (dealNameCheckDto.getIsCoInvestment()) {
      dealFstInvesmentCount += dealRepository.countDealByFundIdAndCompanyShortName(
          dealNameCheckDto.getSecondInvestmentId(),
          dealNameCheckDto.getShortName());
      dealScdInvesmentCount += dealRepository.countDealByScdFundIdAndCompanyShortName(
          dealNameCheckDto.getSecondInvestmentId(),
          dealNameCheckDto.getShortName());
    }
    dealCount = dealFstInvesmentCount + dealScdInvesmentCount;
    return dealCount + dealCountByUniqueIdentifier(dealNameCheckDto) > 0;
  }

  @Override
  public Boolean checkFollowOnInvestment(DealNameCheckDto dealNameCheckDto) {
    List<Deal> deal = dealRepository.findDealByFundIdAndCompanyShortName(
        dealNameCheckDto.getFirstInvestmentId(),
        dealNameCheckDto.getShortName());
    if (!deal.isEmpty()) {
      List<Status> followOnStatus = deal.get(0).getDynamicLifeCycle().getWorkflowDefinition()
          .getFollowOnEnableStatus();
      if (deal.get(0).getDynamicLifeCycle() != null) {
        if (deal.get(0).getDynamicLifeCycle().getWorkflowInstance() != null) {
          Status status = deal.get(0).getDynamicLifeCycle().getWorkflowInstance()
              .getCurrentStatus();
          if (status != null) {
            return followOnStatus.contains(status);
          }
        }
      }

    }

    return false;
  }

  @Override
  public String checkFollowOnInvestmentWorkflow(DealNameCheckDto dealNameCheckDto) {
    List<Deal> deal = dealRepository.findDealByFundIdAndCompanyShortName(
        dealNameCheckDto.getFirstInvestmentId(),
        dealNameCheckDto.getShortName());
    return deal.get(0).getDynamicLifeCycle().getWorkflowDefinition().getFollowOnCustomWorkflow().getName();
  }


  @Override
  public Boolean checkUpdateOperationAccessForCurrentUser(Long dealId) {
    AIUser currentUser = sessionBean.getUser();
    Deal deal = dealRepository.findById(dealId).orElse(null);
    boolean hasUpdateAccess = false;
    if (userRepository.countByIdAndSuperAdminTrue(currentUser.getId()) > 0) {
      return true;
    }
    if (deal.getDealOwners() != null && deal.getDealOwners().contains(currentUser)) {
      return true;
    }
    if (deal.getDynamicRoleBasedAccessConfiguration() != null) {
      RoleBasedAccessConfiguration updateConfig = deal.getDynamicRoleBasedAccessConfiguration()
          .getRoleBasedAccessConfiguration().stream()
          .filter(config -> config.getOperation().equals(OperationTypeEnum.UPDATE))
          .findFirst()
          .orElse(null);
      if (updateConfig != null) {
        hasUpdateAccess = !updateConfig.getBlackListUsers().contains(currentUser)
            && (updateConfig.getWhiteListUsers().contains(currentUser) || this
            .currentUserMemberOfAuthorizedUsersByRoles(updateConfig.getRoles(),
                currentUser));
      }
    }
    return hasUpdateAccess;
  }


  @Override
  public Boolean isDealOwnerUpdatable(Long dealId) {
    Set<String> operations = sessionBean.getUserRolesAndOps().getRoles().stream().map(Role::getOperations).flatMap(Set::stream)
        .map(Operation::getOperation)
        .collect(Collectors.toSet());
    if (operations.contains("ownerUpdateSuperPrivilege")) {
      return true;
    }

    Deal deal = dealRepository.findById(dealId).orElse(null);
    return deal.getDealOwners().isEmpty()
        || (deal.getDealOwners() != null && deal.getDealOwners().contains(sessionBean.getUser()));
  }

  private boolean currentUserMemberOfAuthorizedUsersByRoles(List<Role> roles,
      AIUser currentUser) {
    List<AIUser> authorizedUsers = new ArrayList<>();
    roles.forEach(role ->
        authorizedUsers.addAll(
            userManagementService.extractUsersByRole(roleMapper.roleToRoleDto(role))));
    return authorizedUsers.contains(currentUser);
  }

  @Deprecated // replaced by compliance access right module
  @Override
  @Transactional(readOnly = true)
  public DealViewVisibility checkDealViewVisibility(Long dealId) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    Long currentUserId = sessionBean.getUserId();
    if (userRepository.countByIdAndSuperAdminTrue(sessionBean.getUserId()) > 0
        || (deal.getDealOwners() != null && deal.getDealOwners().contains(sessionBean.getUser()))
        || deal.getDynamicDealTeam().getTeamMembers().stream()
        .mapToLong(teamMemberInstance -> teamMemberInstance.getConcreteUser().getId())
        .boxed().anyMatch(id -> id.equals(currentUserId))) {
      return DealViewVisibility.ALL;
    } else {
      AIUser currentUser = userRepository.findById(currentUserId).orElse(null);
      Set<Operation> operations = currentUser.getRoles().stream()
          .flatMap(role -> role.getOperations().stream()).collect(Collectors.toSet());
      boolean hasViewOperation = operations.stream().anyMatch(
          operation -> StringUtils.equals(operation.getOperation(), VIEW_OVERVIEW_OPERATION));
      boolean hasViewAllDetailsOperation = operations.stream().anyMatch(
          operation -> StringUtils.equals(operation.getOperation(),
              VIEW_ALL_DETAILS_OPERATION));
      return hasViewOperation ? (hasViewAllDetailsOperation ? DealViewVisibility.ALL
          : DealViewVisibility.PARTIAL) : DealViewVisibility.NONE;
    }
  }
}
