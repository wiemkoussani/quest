package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import java.io.IOException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IMetricExportService {

  DocumentDto exportMetrics(HttpServletRequest request, HttpServletResponse response,
      Long companyId,
      String category, MetricFilterDto filter, QuestAppTypeEnum modeType) throws IOException;
}
