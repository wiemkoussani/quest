package com.africinvest.erp.domain.company;

import com.africinvest.erp.domain.userManagement.AIUser;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ManualAlertNotification extends AlertNotification {

  @ManyToOne(fetch = FetchType.LAZY)
  private Alert alert;

  @ManyToOne
  private AIUser validator;

  public ManualAlertNotification() {
  }
}
