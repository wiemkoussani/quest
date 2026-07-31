package com.africinvest.erp.dto.commons;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.AlertStateEnum;
import com.africinvest.erp.enumerations.GenericAlertTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AlertNotificationRetrievalDependencies {

  private GenericAlertTypeEnum genericType;

  private AIUser currentUser;

  private AlertStateEnum state;

  private int page;

  public AlertNotificationRetrievalDependencies(GenericAlertTypeEnum genericType,
      AIUser currentUser, AlertStateEnum state, int page) {
    this.genericType = genericType;
    this.currentUser = currentUser;
    this.state = state;
    this.page = page;
  }
}
