package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleFilter;
import java.io.IOException;

public interface IInvestorCashflowScheduleExportService {

  DocumentDto exportInvestorCashflowSchedule(InvestorCashflowScheduleFilter filter)
      throws IOException;
}
