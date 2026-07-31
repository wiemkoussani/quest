package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.dealAndCompanyOpportunity.CompanyOpportunity;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CompanyOpportunityStatusHistory extends StatusHistory {

  @ManyToOne(fetch = FetchType.LAZY)
  CompanyOpportunity companyOpportunity;

  public CompanyOpportunityStatusHistory(CompanyOpportunity companyOpportunity, TaskStatusEnum status, String comment) {
    super(status, comment);
    this.companyOpportunity = companyOpportunity;
  }
}
