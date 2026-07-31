package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.investor.Investor;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class InvestorExtraDetails extends ExtraDetails implements Serializable {
  String category;

  public InvestorExtraDetails(Investor investor) {
    if (investor != null) {
      this.category = investor.getInvestorCategory() != null && investor.getInvestorCategory().getValue() != null ? investor.getInvestorCategory().getValue() : null;
    }
  }
}
