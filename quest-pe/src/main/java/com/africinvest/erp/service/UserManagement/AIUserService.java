package com.africinvest.erp.service.UserManagement;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.dto.userManagement.AIUserModelDTO;
import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
import com.africinvest.erp.dto.userManagement.OwnerDelegationDto;
import com.africinvest.erp.enumerations.Language;
import java.security.Principal;
import java.util.List;
import jakarta.transaction.Transactional;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface AIUserService extends UserDetailsService {

  public AIUser save(AIUser user);

  public boolean validateUsername(String username);

  public boolean validatePortalUsername(String username);

  public boolean validatePortalMail(String email);

  public Boolean validateUniqueUserMail(String email);

  public List<AIUserDto> getUsers(String word, List<AIUserDto> users, Long currentUserId, boolean isConversationRelated)
      throws InterruptedException;

  public Language getLanguageByPrincipal(Principal principal);

  AIUser getUserByPrincipal(Principal principal);
  AIUserModelDTO getUserModelByPrincipal(Principal principal);

  AIUserProfileViewDto getByUsername(String username);

  @Transactional
  OwnerDelegationDto delegateAIUserOwnership(OwnerDelegationDto ownerDelegation);

  boolean checkOwnershipDeletable(OwnerDelegationDto ownerDelegation);

  boolean deleteOwnership(OwnerDelegationDto ownerDelegation);
}
