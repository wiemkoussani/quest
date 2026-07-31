package com.africinvest.erp.service.impl.notification;

import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.repository.task.InvestorMessageNotificationRepository;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import com.africinvest.erp.service.notification.IChatInvestorNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;

@Service
@RequiredArgsConstructor
public class ChatInvestorNotificationServiceImpl implements IChatInvestorNotificationService {

  private final InvestorMessageNotificationRepository investorMessageNotificationRepository;

  private final InvestorPortalUserRepository investorPortalUserRepository;

  private final InvestorPortalSession investorPortalSession;

  @Override
  public Long getUnseenChatMessagesCount(Principal principal) {
    InvestorPortalUser investorPortalUser = investorPortalUserRepository.findByLogin(principal.getName());
    return investorMessageNotificationRepository.countAllBySeenFalseAndInvestorReceiverAndConcernedInvestor(investorPortalUser, investorPortalSession.getActiveInvestor());
  }

  @Override
  @Transactional
  public void markChatMessagesAsSeen(Principal principal) {
    InvestorPortalUser investorPortalUser = investorPortalUserRepository.findByLogin(principal.getName());
    investorMessageNotificationRepository.markChatMessagesSeenByInvestor(investorPortalUser);
  }
}
