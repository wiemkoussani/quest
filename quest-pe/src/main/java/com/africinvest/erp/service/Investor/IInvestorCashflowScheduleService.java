package com.africinvest.erp.service.Investor;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleFilter;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleItem;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleParameters;

public interface IInvestorCashflowScheduleService {

  public InvestorCashflowScheduleParameters getParameters();

  public ResultListWrapper<InvestorCashflowScheduleItem> simulateInvestorCashflowSchedule(
      InvestorCashflowScheduleFilter filter);

}
