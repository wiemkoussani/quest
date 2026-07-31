package com.africinvest.erp.service.exportExcelCSV.valuation;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.valuation.ValuationExportDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.PageRequest;

public interface IValuationExportService {

  DocumentDto exportEnhancedValuationList(
      HttpServletRequest request,
      HttpServletResponse response,
      ValuationExportDto valuationExportDto,
      SpecificationConfig specificationConfig,
      PageRequest pageRequest)
      throws DocumentNotFoundException;

}
