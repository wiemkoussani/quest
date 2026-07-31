package com.africinvest.erp.controller.ExportExcelCsv.contact;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.crm.ContactExportDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.exportExcelCSV.contcts.IContactExportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/contacts")
public class ContactExportController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IContactExportService contactExportService;

  @PostMapping(value = "/export")
  @PreAuthorize(value = "hasPermission(#user,'exportContactsToExcel')")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportFiltredContacts(
      HttpServletRequest request,
      HttpServletResponse response,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody ContactExportDto contactExportDto) {

    try {
      SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
          groupByField, searchTerm);
      DocumentDto document =
          contactExportService.exportFiltredContacts(
              request, response, contactExportDto, specificationConfig);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/export/filter")
  @PreAuthorize(value = "hasPermission(#user,'exportContactsToExcel')")
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody ResponseEntity<DocumentDto> exportAllContacts(
      HttpServletRequest request, HttpServletResponse response) {
    try {
      DocumentDto document = contactExportService.exportAllContacts(request, response);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


}
