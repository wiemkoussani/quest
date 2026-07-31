package com.africinvest.erp.repository.task;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.task.MessageNotification;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;


public interface InvestorMessageNotificationRepository extends CrudRepository<MessageNotification, Long> {

  @Modifying
  @Query(value = "update MessageNotification set seen = true where investorReceiver = ?1")
  void markChatMessagesSeenByInvestor(InvestorPortalUser investorPortalUser);

  Long countAllBySeenFalseAndInvestorReceiverAndConcernedInvestor(InvestorPortalUser investorPortalUser, Investor investor);


}
