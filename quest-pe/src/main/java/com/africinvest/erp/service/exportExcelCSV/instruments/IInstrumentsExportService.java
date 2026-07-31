package com.africinvest.erp.service.exportExcelCSV.instruments;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.InstrumentsExportDto.InstrumentsExportDto;

public interface IInstrumentsExportService {
  DocumentDto exportInstruments(
      Long companyId,
      InstrumentsExportDto filter,
      SpecificationConfig specificationConfig);
}
