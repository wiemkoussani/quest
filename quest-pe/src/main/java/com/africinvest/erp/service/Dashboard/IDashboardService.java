package com.africinvest.erp.service.Dashboard;

import com.africinvest.erp.dto.dashboard.DashboardStatisticDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.DocumentNotFoundException;

public interface IDashboardService {

  DashboardStatisticDto getDashboard();

  public DocumentDto exportInvestorCapitalAccount(Long... investorId) throws DocumentNotFoundException;
}
