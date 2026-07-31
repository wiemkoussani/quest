package com.africinvest.erp.service.Commons;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.receivable.ReceivableExportDto;

public interface IReceivableExportService {
  DocumentDto exportReceivable(
      SpecificationConfig specificationConfig,
      ReceivableExportDto receivableExportDto,
      String receivableType);
}
