package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.domain.userManagement.AIUser;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class TaskOpportunityFactoryWrapper {
  private AIUser concernedUser;
  private DealOpportunity dealOpportunity;
}
