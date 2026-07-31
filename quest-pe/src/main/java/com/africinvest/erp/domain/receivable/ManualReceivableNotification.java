package com.africinvest.erp.domain.receivable;

import com.africinvest.erp.domain.company.AlertNotification;
import com.africinvest.erp.domain.userManagement.AIUser;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ManualReceivableNotification extends AlertNotification {

  @ManyToOne(fetch = FetchType.LAZY)
  private Receivable receivable;

  @ManyToOne
  private AIUser validator;

  public ManualReceivableNotification() {
  }
}
