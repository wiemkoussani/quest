package com.africinvest.erp.service.impl.exportExcelCSV.receivable;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.receivable.ReceivableExportDto;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import com.africinvest.erp.service.Commons.IReceivableExportService;
import com.africinvest.erp.service.Commons.IReceivableService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReceivableExportServiceImpl implements IReceivableExportService {
  private final IReceivableService receivableService;
  private final ICellBuilder<ReceivableDto> cellBuilder;
  private final GenericExportService genericExportService;

  @Override
  public DocumentDto exportReceivable(
      SpecificationConfig specificationConfig,
      ReceivableExportDto receivableExportDto,
      String receivableType) {
    
    List<ReceivableDto> receivables =
        receivableService.getAllReceivables(
            receivableExportDto.getFilterDto(), specificationConfig, receivableType);

    return genericExportService.createAndSaveExportDocument(
        receivableExportDto, receivables, this.cellBuilder, "receivables.csv");
  }
}
