package com.africinvest.erp.domain.complianceAlert;

import com.africinvest.erp.domain.company.AlertNotification;
import com.africinvest.erp.domain.deal.Deal;
import java.util.Set;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DealRuleAlertNotification extends AlertNotification {

  @ManyToOne(fetch = FetchType.LAZY)
  private Deal deal;
  @ManyToOne
  private ComplianceAlert complianceAlert;

  private String dealName;
  @ElementCollection
  private Set<Long> receiverIds;

}
