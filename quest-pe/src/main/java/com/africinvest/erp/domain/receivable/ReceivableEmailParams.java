package com.africinvest.erp.domain.receivable;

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
public class ReceivableEmailParams extends EmailParams {

  @ManyToOne
  private AIUser organizer;

  @ManyToOne
  private Receivable receivable;

  @ManyToOne
  private Deal deal;

  public ReceivableEmailParams() {
  }

  public ReceivableEmailParams(AIUser organizer, Receivable receivable, Deal deal) {
    this.organizer = organizer;
    this.receivable = receivable;
    this.deal = deal;
  }
  public ReceivableEmailParams(AIUser organizer, Receivable receivable) {
    this.organizer = organizer;
    this.receivable = receivable;
  }
}
