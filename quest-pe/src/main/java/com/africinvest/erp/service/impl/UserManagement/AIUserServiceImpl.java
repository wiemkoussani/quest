package com.africinvest.erp.service.impl.UserManagement;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.dto.userManagement.AIUserModelDTO;
import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
import com.africinvest.erp.dto.userManagement.OwnerDelegationDto;
import com.africinvest.erp.enumerations.Language;
import com.africinvest.erp.exception.custom.ResourceNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import com.africinvest.erp.service.UserManagement.AIUserService;
import java.security.Principal;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of the user service used to manage users
 **/

@Service
@RequiredArgsConstructor
@Transactional
public class AIUserServiceImpl implements AIUserService {

  private final InvestorPortalUserRepository ipUserRepository;
  private final AIUserRepository userRepository;
  private final CompanyRepository companyRepository;
  private final InvestorRepository investorRepository;
  private final InvestorVehicleRepository investorVehicleRepository;
  private final ContactRepository contactRepository;
  private final DealRepository dealRepository;
  private final FundRepository fundRepository;
  private final AIUserMapper aiUserMapper;
  private final DynamicLinkRepository dynamicLinksRepository;
  private final SessionBean sessionBean;
  Logger logger = LoggerFactory.getLogger(AIUserServiceImpl.class);
  @Value("${application.unlockAccountUrl}")
  private String unlockAccountUrl;

  @Override
  @Transactional(readOnly = true)
  public UserDetails loadUserByUsername(String username) {
    // get user with roles only
    AIUser user = userRepository.findByLoginWithRoles(username);
    if (user == null) {
      throw new UsernameNotFoundException("User not found: " + username);
    }
    // initialize operations for each role
    for (Role role : user.getRoles()) {
      Hibernate.initialize(role.getOperations());
    }

    return user;
  }

  public AIUser save(AIUser user) {
    return userRepository.save(user);
  }


  public boolean validateUsername(String username) {
    int count = userRepository.countByLogin(username);
    if (count == 0) {
      return false;
    } else {
      return true;
    }
  }

  @Override
  public boolean validatePortalUsername(String username) {
    int count = ipUserRepository.countByLogin(username);
    if (count == 0) {
      return false;
    } else {
      return true;
    }
  }

  @Override
  public boolean validatePortalMail(String email) {
    int count = ipUserRepository.countByEmail(email);
    if (count == 0) {
      return false;
    } else {
      return true;
    }
  }

  @Override
  public Boolean validateUniqueUserMail(String email) {
    Long count = userRepository.findMailExistance(email);
    return count > 0;
  }

  @Override
  public List<AIUserDto> getUsers(String word, List<AIUserDto> users, Long currentUserId, boolean isConversationRelated)
      throws InterruptedException {
    List<AIUserDto> result = new ArrayList<>();
    List<AIUser> entities = userRepository.findByWord(word);
    List<Long> usersIds = users.stream().map(AIUserDto::getId).toList();
    AIUser currentUser = userRepository.findById(currentUserId).get();
    List<AIUser> filteredUsers = entities.stream().filter(user -> !(usersIds.contains(user.getId())))
        .filter(user -> isConversationRelated ? true : !user.getId().equals(currentUser.getId())).toList();
    for (AIUser aeSummary : filteredUsers) {
      result.add(aiUserMapper.aiUserToSimpleAIUserDto(aeSummary));
    }

    Collections.sort(result,
        new Comparator<>() {
          @Override
          public int compare(AIUserDto o1, AIUserDto o2) {
            int comparaison = o1.getLastName().compareToIgnoreCase(o2.getLastName());
            if (comparaison == 0) {
              comparaison = o1.getFirstName().compareToIgnoreCase(o2.getFirstName());
            }
            return comparaison;
          }
        });
    return result;
  }

  @Override
  public Language getLanguageByPrincipal(Principal principal) {
    return Optional.ofNullable(userRepository.findByLogin(principal.getName()))
        .map(AIUser::getLanguage)
        .map(lang -> "French".equalsIgnoreCase(lang) ? Language.FR : Language.EN)
        .orElse(Language.EN);
  }

  @Override
  public AIUser getUserByPrincipal(Principal principal) {
    if (principal == null) {
      throw new ResourceNotFoundException("Principal is null");
    }
    String username = principal.getName();
    return getUserByUsername(username);
  }

  @Override
  public AIUserModelDTO getUserModelByPrincipal(Principal principal) {
    AIUser user = getUserByPrincipal(principal);
    return aiUserMapper.aiUserToAIUserModelDTO(user);
  }

  private AIUser getUserByUsername(String username) {
    AIUser user = userRepository.findByLogin(username);
    if (user == null) {
      throw new ResourceNotFoundException("User " + username + " not found");
    }
    return user;
  }


  @Override
  public AIUserProfileViewDto getByUsername(String username) {
    return aiUserMapper.aiUserToAIUserProfileViewDto(userRepository.findByLogin(username));
  }

  @Override
  @Transactional
  public OwnerDelegationDto delegateAIUserOwnership(OwnerDelegationDto ownerDelegation) {
    Long delegateOwnerId = ownerDelegation.getDelegate() != null ? ownerDelegation.getDelegate().getId() : null;
    Long originalOwnerId = ownerDelegation.getOriginalOwnerId();
    if (originalOwnerId == null || delegateOwnerId == null || ownerDelegation.getEntitiesIds().contains(null)) {
      return null;
    } else if (originalOwnerId.equals(delegateOwnerId)) {
      return null;
    }
    Set<Long> entitiesIds = ownerDelegation.getEntitiesIds();
    switch (ownerDelegation.getEntityType()) {
      case CONTACT -> {
        userRepository.deleteOldContactsOwnerWhereNewOwnerExists(delegateOwnerId, originalOwnerId, entitiesIds);
        userRepository.updateContactsOwner(delegateOwnerId, originalOwnerId, entitiesIds);
        userRepository.deleteOldContactsOwnerShortcutsWhereNewOwnerExists(delegateOwnerId, originalOwnerId, entitiesIds);
        userRepository.updateContactsOwnerShortcuts(delegateOwnerId, originalOwnerId, entitiesIds);
        this.updateDynamicLinks(delegateOwnerId, originalOwnerId, entitiesIds);
        entitiesIds.forEach(contactRepository::toggleAuditField);
      }
      case FUND -> {
        userRepository.deleteOldFundsOwnerWhereNewOwnerExists(delegateOwnerId, originalOwnerId, entitiesIds);
        userRepository.updateFundsOwner(delegateOwnerId, originalOwnerId, entitiesIds);
        entitiesIds.forEach(fundRepository::toggleAuditField);
      }
      case COMPANY -> {
        userRepository.deleteOldCompaniesOwnerWhereNewOwnerExists(delegateOwnerId, originalOwnerId, entitiesIds);
        userRepository.updateCompaniesOwner(delegateOwnerId, originalOwnerId, entitiesIds);
        entitiesIds.forEach(companyRepository::toggleAuditField);
      }
      case DEAL -> {
        userRepository.deleteOldDealsOwnerWhereNewOwnerExists(delegateOwnerId, originalOwnerId, entitiesIds);
        userRepository.updateDealsOwner(delegateOwnerId, originalOwnerId, entitiesIds);
        entitiesIds.forEach(dealRepository::toggleAuditField);
      }
      case INVESTOR -> {
        userRepository.deleteOldInvestorsOwnerWhereNewOwnerExists(delegateOwnerId, originalOwnerId, entitiesIds);
        userRepository.updateInvestorsOwner(delegateOwnerId, originalOwnerId, entitiesIds);
        entitiesIds.forEach(investorRepository::toggleAuditField);
      }
      case INVESTOR_VEHICLE -> {
        userRepository.deleteOldInvestorVehiclesOwnerWhereNewOwnerExists(delegateOwnerId, originalOwnerId, entitiesIds);
        userRepository.updateInvestorVehiclesOwner(delegateOwnerId, originalOwnerId, entitiesIds);
        entitiesIds.forEach(investorVehicleRepository::toggleAuditField);
      }
      default -> {
        return null;
      }
    }
    return ownerDelegation;
  }

  @Transactional
  public void updateDynamicLinks(Long delegateOwnerId, Long originalOwnerId, Set<Long> entitiesIds) {
    dynamicLinksRepository.updateByUser_IdAndEntitySummary_IdAndLinkType(originalOwnerId, delegateOwnerId, entitiesIds,
        LinkTypeEnum.CONTACT_OWNER.getLabelKey());
  }

  @Override
  public boolean checkOwnershipDeletable(OwnerDelegationDto ownerDelegation) {
    boolean result = false;
    Long originalOwnerId = ownerDelegation.getOriginalOwnerId();
    if (originalOwnerId == null || ownerDelegation.getEntitiesIds().contains(null)) {
      return result;
    }
    List<Long> entitiesIds = ownerDelegation.getEntitiesIds().stream().toList();
    switch (ownerDelegation.getEntityType()) {
      case CONTACT -> {
        List<Contact> entities = contactRepository.findAllByIdIn(entitiesIds);
        for (Contact entity : entities) {
          if (entity.getOwnersSet().size() <= 1) {
            return result;
          }
        }
      }
      case FUND -> {
        List<Fund> entities = fundRepository.findByIds(entitiesIds);
        for (Fund entity : entities) {
          if (entity.getOwnersSet().size() <= 1) {
            return result;
          }
        }
      }
      case COMPANY -> {
        List<Company> entities = companyRepository.findByIds(entitiesIds);
        for (Company entity : entities) {
          if (entity.getOwnersSet().size() <= 1) {
            return result;
          }
        }
      }
      case DEAL -> {
        List<Deal> entities = (List<Deal>) dealRepository.findAllById(entitiesIds);
        for (Deal entity : entities) {
          if (entity.getOwnersSet().size() <= 1) {
            return result;
          }
        }
      }
      case INVESTOR -> {
        List<Investor> entities = investorRepository.findByIds(entitiesIds);
        for (Investor entity : entities) {
          if (entity.getOwnersSet().size() <= 1) {
            return result;
          }
        }
      }
      case INVESTOR_VEHICLE -> {
        List<InvestorVehicle> entities = investorVehicleRepository.findByIdIn(entitiesIds);
        for (InvestorVehicle entity : entities) {
          if (entity.getOwnersSet().size() <= 1) {
            return result;
          }
        }
      }
      default -> {
        return result;
      }
    }
    return true;
  }

  @Override
  public boolean deleteOwnership(OwnerDelegationDto ownerDelegation) {
    boolean result = false;
    Long originalOwnerId = ownerDelegation.getOriginalOwnerId();
    if (originalOwnerId == null || ownerDelegation.getEntitiesIds().contains(null)) {
      return result;
    }
    Set<Long> entitiesIds = ownerDelegation.getEntitiesIds();
    switch (ownerDelegation.getEntityType()) {
      case CONTACT -> {
        userRepository.deleteOldContactsOwner(originalOwnerId, entitiesIds);
        userRepository.deleteOldContactsOwnerShortcut(originalOwnerId, entitiesIds);
        this.deleteOwnerShipDynamicLink(originalOwnerId);
        entitiesIds.forEach(contactRepository::toggleAuditField);
      }
      case FUND -> {
        userRepository.deleteOldFundsOwner(originalOwnerId, entitiesIds);
        entitiesIds.forEach(fundRepository::toggleAuditField);
      }
      case COMPANY -> {
        userRepository.deleteOldCompaniesOwner(originalOwnerId, entitiesIds);
        entitiesIds.forEach(companyRepository::toggleAuditField);
      }
      case DEAL -> {
        userRepository.deleteOldDealsOwner(originalOwnerId, entitiesIds);
        entitiesIds.forEach(dealRepository::toggleAuditField);
      }
      case INVESTOR -> {
        userRepository.deleteOldInvestorsOwner(originalOwnerId, entitiesIds);
        entitiesIds.forEach(investorRepository::toggleAuditField);
      }
      case INVESTOR_VEHICLE -> {
        userRepository.deleteOldInvestorVehiclesOwner(originalOwnerId, entitiesIds);
        entitiesIds.forEach(investorVehicleRepository::toggleAuditField);
      }
      default -> {
        return result;
      }
    }
    return true;
  }

  @Transactional
  public void deleteOwnerShipDynamicLink(Long originalOwnerId) {
    dynamicLinksRepository.deleteByUser_IdLinkType(originalOwnerId, LinkTypeEnum.CONTACT_OWNER.getLabelKey());
  }
}
