package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.exportExcelCSV.ITemplateExportService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/templates")
public class TemplateExportController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final ITemplateExportService templateExportService;

  @PostMapping(value = "/export/template-schema/{templateId}")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportTemplateSchema(
      @PathVariable(required = true) Long templateId) {
    try {
      DocumentDto document = templateExportService.exportTemplate(templateId);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
