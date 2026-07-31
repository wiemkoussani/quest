package com.africinvest.erp.domain.company;

import com.africinvest.erp.domain.commons.EmailParams;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AlertEmailParams extends EmailParams {

  @ManyToOne
  private AIUser organizer;

  @ManyToOne
  private Alert alert;

  @ManyToOne
  private Deal deal;

  public AlertEmailParams() {
  }

  public AlertEmailParams(AIUser organizer, Alert alert) {
    this.organizer = organizer;
    this.alert = alert;
  }

  public AlertEmailParams(AIUser user, Alert alert, Deal deal) {
    this.organizer = organizer;
    this.alert = alert;
    this.organizer = organizer;
    this.deal = deal;
  }
}
