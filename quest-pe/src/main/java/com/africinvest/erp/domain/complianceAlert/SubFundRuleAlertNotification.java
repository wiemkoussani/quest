package com.africinvest.erp.domain.complianceAlert;

import com.africinvest.erp.domain.company.AlertNotification;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.SubFund;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Entity
@Getter
@Setter
public class SubFundRuleAlertNotification extends AlertNotification {

  @ManyToOne(fetch = FetchType.LAZY)
  private SubFund subFund;
  @ManyToOne
  private ComplianceAlert complianceAlert;

  private String subFundName;
  @ElementCollection
  private Set<Long> receiverIds;

}
