package com.africinvest.erp.dto.deal;

import com.africinvest.erp.views.InvestmentEntityView;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DealInvestmentsView {

  private InvestmentEntityView firstInvestment;

  private InvestmentEntityView secondInvestment;

  private List<InvestmentEntityView> coInvestments;
}
