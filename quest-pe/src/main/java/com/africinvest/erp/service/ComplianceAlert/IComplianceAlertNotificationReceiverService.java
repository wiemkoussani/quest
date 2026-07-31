package com.africinvest.erp.service.ComplianceAlert;

import com.africinvest.erp.domain.commons.AlertAssignee;
import com.africinvest.erp.domain.complianceRule.ComplianceEntityField;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Collection;
import java.util.List;

public interface IComplianceAlertNotificationReceiverService {


  List<AIUser> getReceivers(Collection<AlertAssignee> assigneeList,
      Collection<ComplianceEntityField> fieldList, Object entity);

}
