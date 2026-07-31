package com.africinvest.erp.service.Reporting;

import com.africinvest.erp.dto.financial.FinancialsCustomWidgetConfiguration;
import com.africinvest.erp.dto.reporting.ReportingResultChart;
import java.util.List;

public interface IFinancialsReportingService {

  List<ReportingResultChart> getData(FinancialsCustomWidgetConfiguration widgetConfig);
}
