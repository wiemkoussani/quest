package com.africinvest.erp.service.exportExcelCSV.events;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.events.EventsExportDto;

public interface IEventExportService {
  DocumentDto exportEvents(
      SpecificationConfig specificationConfig,
      EventsExportDto receivableExportDto,
      String displayEventParam);
}
