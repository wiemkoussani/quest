package com.africinvest.erp.service.Commons;

import com.africinvest.erp.domain.committee.ActionFollowUp;
import com.africinvest.erp.domain.commons.DynamicTeam;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import java.util.Set;
import jakarta.transaction.Transactional;

public interface IAsynchronousReminderService {

  public void sendReceivableReminderMail(String senderName, String lenderName, Set<String> teamEmails,
      String combinationName, AIUser organizer, Receivable receivable,
      boolean... isCancelEmail);

  public void sendAlertReminderMail(AIUser organizer, Alert alert, boolean... isCancelEmail);

  @Transactional
  void sendFollowUpDecisionReminderMail(ActionFollowUp actionFollowUp, AIUser organizer,
      List<AIUser> owners);

  Set<String> extractEmailsListFromTeam(DynamicTeam team);
}
