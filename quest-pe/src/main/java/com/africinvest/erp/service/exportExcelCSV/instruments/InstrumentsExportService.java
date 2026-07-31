package com.africinvest.erp.service.exportExcelCSV.instruments;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.InstrumentsExportDto.InstrumentsExportDto;
import com.africinvest.erp.dto.financialInstrument.InstrumentInfoDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.financialInstrument.IInstrumentInfoService;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InstrumentsExportService implements IInstrumentsExportService {
  private final ICellBuilder<InstrumentInfoDto> cellBuilder;
  private final GenericExportService genericExportService;
  private final IInstrumentInfoService instrumentInfoService;
  @Override
  public DocumentDto exportInstruments(Long companyId,InstrumentsExportDto instrumentsExportDto, SpecificationConfig specificationConfig) {
    List<InstrumentInfoDto> instruments = this.instrumentInfoService.getInstrumentInfoList(companyId,specificationConfig);
    return genericExportService.createAndSaveExportDocument(instrumentsExportDto, instruments, this.cellBuilder, "instruments.csv");
  }
}
