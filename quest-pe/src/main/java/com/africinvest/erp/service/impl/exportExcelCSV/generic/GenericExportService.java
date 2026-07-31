package com.africinvest.erp.service.impl.exportExcelCSV.generic;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GenericExportService {
  private final DocumentMapper documentMapper;
  private final DocumentRepository documentRepository;

  @Value("${application.temporaryFileImport}")
  private String exportPath;

  public <T, K extends ICellBuilder<T>> DocumentDto createAndSaveExportDocument(
      IExport<?, ExportVisibilityDto> exportDto,
      List<T> elementsToExport,
      K cellBuilder,
      String documentName) {
    return GenericExport.createAndSaveExportDocument(
        exportDto,
        elementsToExport,
        cellBuilder,
        documentName,
        exportPath,
        documentMapper,
        documentRepository);
  }
}
