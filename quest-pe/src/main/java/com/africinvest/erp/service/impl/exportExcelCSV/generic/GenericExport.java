package com.africinvest.erp.service.impl.exportExcelCSV.generic;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.utils.FileUtils;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;


public class GenericExport {

  private GenericExport() {
    throw new IllegalStateException("Utility class");
  }

  public static <T, K extends ICellBuilder<T>> DocumentDto createAndSaveExportDocument(
      IExport<?, ExportVisibilityDto> exportDto,
      List<T> elementsToExport,
      K cellBuilder,
      String documentName,
      String exportPath,
      DocumentMapper documentMapper,
      DocumentRepository documentRepository) {

    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".csv";
    Locale.setDefault(Locale.FRANCE);

    try (BufferedWriter writer =
        new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8));
        CSVPrinter csvPrinter =
            new CSVPrinter(writer, CSVFormat.EXCEL.withDelimiter(';'))) {
      writer.write('\ufeff');


      csvPrinter.printRecord(cellBuilder.createCellsHeader(exportDto.getExportVisibilityListDto()));


      for (T elemntToExport : elementsToExport) {
        csvPrinter.printRecord(
            cellBuilder.createCellsValue(elemntToExport, exportDto.getExportVisibilityListDto()));
      }

      csvPrinter.flush();
      Document document = new Document(documentName, uniqueName + ".csv", filePath);
      return documentMapper.documentToDocumentDto(documentRepository.save(document));

    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
