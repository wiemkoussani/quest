package com.africinvest.erp.domain.complianceAlert;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.AlertNotification;
import java.util.Set;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AfricinvestEntityRuleAlertNotification extends AlertNotification {

  @ManyToOne
  private AfricinvestEntity africinvestEntity;
  @ManyToOne
  private ComplianceAlert complianceAlert;

  @ElementCollection
  private Set<Long> receiverIds;

}
