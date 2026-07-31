package com.africinvest.erp.service.impl.complianceAlert;

import com.africinvest.erp.domain.commons.AlertAssignee;
import com.africinvest.erp.domain.complianceRule.ComplianceEntityField;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertNotificationReceiverService;
import com.africinvest.erp.service.impl.Commons.AlertAssigneeService;
import com.africinvest.erp.service.impl.ComplianceRule.AfricaInvestReflectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplianceAlertNotificationReceiverService implements
    IComplianceAlertNotificationReceiverService {

  private final AlertAssigneeService alertAssigneeService;

  @Override
  @Transactional
  public List<AIUser> getReceivers(Collection<AlertAssignee> assigneeList,
                                   Collection<ComplianceEntityField> fieldList, Object entity) {
    List<AIUser> result = new ArrayList<>();
    result.addAll(alertAssigneeService.toAIUser(assigneeList));
    result.addAll(AfricaInvestReflectionService.getAttribute(entity, fieldList));
    return result;
  }
}
