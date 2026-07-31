package com.africinvest.erp.controller.financial;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.exportExcelCSV.IFinancialExportService;
import com.africinvest.erp.service.impl.importExcel.FinancialsImportTask;
import com.africinvest.erp.service.importExcel.IFinancialsImport;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/financials")
public class FinancialImportExportController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IFinancialsImport iFinancialsImport;
  private final IFinancialExportService financialExportService;
  private final SessionBean session;
  @Value("${application.temporaryFileImport}")
  private String importPath;


  @PostMapping(value = "/import")
  public void sendFileToImportService(MultipartHttpServletRequest request,
      HttpServletResponse response)
      throws IllegalStateException, IOException {
    Iterator<String> itr = request.getFileNames();
    MultipartFile mpf = null;
    while (itr.hasNext()) {
      mpf = request.getFile(itr.next());
      String filePath = importPath + mpf.getOriginalFilename();
      File convFile = new File(filePath);
      mpf.transferTo(convFile);
      FinancialsImportTask financialsImportTask = new FinancialsImportTask(convFile,
          iFinancialsImport,
          session.getUser());
      Thread t = new Thread(financialsImportTask);
      t.start();

    }

  }

  @PostMapping(value = "/templates/import")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> generateImportTemplate(
      HttpServletRequest request,
      HttpServletResponse response,
      @RequestParam(name = "financialSector", required = true) String financialSector) {
    try {
      DocumentDto document = financialExportService.exportTemplate(request, response,
          financialSector);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
