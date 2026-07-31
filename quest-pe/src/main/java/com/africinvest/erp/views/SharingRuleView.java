package com.africinvest.erp.views;

import com.africinvest.erp.domain.complianceRule.ComplianceRule;

public interface SharingRuleView {

  Long getId();

  ComplianceRule getUserRule();

  ComplianceRule getEntityRule();
}