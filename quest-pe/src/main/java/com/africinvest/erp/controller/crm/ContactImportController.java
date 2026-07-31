package com.africinvest.erp.controller.crm;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.TemplateFieldsDto;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.dto.importExcel.contacts.ContactsToImportDto;
import com.africinvest.erp.dto.importExcel.contacts.ExtractedContactDto;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.service.exportExcelCSV.IDataValidationService;
import com.africinvest.erp.service.exportExcelCSV.contcts.IContactExportService;
import com.africinvest.erp.service.impl.importExcel.ContactImportTask;
import com.africinvest.erp.service.importExcel.IContactImport;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.utils.TemplateExportHeaderUtils;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/import/contacts")
public class ContactImportController {

  private static final ImportTypeEnum importTypeEnum = ImportTypeEnum.CONTACT;
  private final IImportService importService;
  private final IContactImport iContactImport;
  private final SessionBean session;
  private final IContactExportService contactExportService;
  private final IDataValidationService dataValidationService;
  @Value("${application.temporaryFileImport}")
  private String importPath;
  @Value("${application.client}")
  private String client;


  // *** Upload template file contacts to upload
  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public void sendFileToImportService(MultipartHttpServletRequest request)
      throws IllegalStateException, IOException {
    AIUser currentUser = session.getUser();
    File convFile = importService.getConvertedImportFile(request, importTypeEnum, currentUser);
    iContactImport.importContacts(convFile, currentUser);
  }


  // *** Upload non template file contacts to dynamic upload
  @GetMapping(value = "/templates/{id}")
  @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<List<ExtractedContactDto>> getContactsFromDynamicTemplate(
      @PathVariable Long id) throws IllegalStateException {
    List<ExtractedContactDto> contacts = iContactImport.getContactsDynamic(id, session.getUser());
    return new ResponseEntity<>(contacts, HttpStatus.OK);
  }

  @PostMapping(value = "/dynamic")
  @PreAuthorize(value = "hasPermission(#user, 'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<List<EnabledEntity>> saveImportedContactsDynamic(
      @RequestBody ContactsToImportDto info)
      throws IOException, InvalidFormatException, AfricinvestEntitySummaryNotFoundException {
    List<EnabledEntity> enabledEntities = iContactImport.saveContactsDynamic(info.getTemplateId(),
        info.getFileId(), info.getEntities(), info.getEnabledEntities(), info.getSelectedSheets(),
        info.getSelectedColumns(), session.getUser());
    return new ResponseEntity<>(enabledEntities, HttpStatus.OK);
  }

  @GetMapping(value = "/templates/fields")
  @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<TemplateFieldsDto> getContactTemplateFields() {
    List<TemplateHeader> headers = dataValidationService.getTemplateHeaders(importTypeEnum);
    return new ResponseEntity<>(new TemplateFieldsDto(TemplateExportHeaderUtils.getHeaders(headers),
        TemplateExportHeaderUtils.getRequiredHeaders(headers)), HttpStatus.OK);
  }

  @PostMapping(value = "/templates/generate")
  public @ResponseBody ResponseEntity<DocumentDto> generateContactImportTemplate() {
    return new ResponseEntity<>(contactExportService.exportContactTemplate(), HttpStatus.OK);
  }

  @PostMapping(value = "/send-file-to-import-service")
  @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public void sendFileToImportService(MultipartHttpServletRequest request,
      HttpServletResponse response) throws IllegalStateException, IOException {
    Iterator<String> itr = request.getFileNames();
    MultipartFile mpf = null;
    while (itr.hasNext()) {
      mpf = request.getFile(itr.next());
      String filePath = importPath + mpf.getOriginalFilename();
      File convFile = new File(filePath);
      mpf.transferTo(convFile);
      AIUser currentUser = session.getUser();
      ContactImportTask contactImportTask = new ContactImportTask(convFile, iContactImport,
          currentUser);
      Thread t = new Thread(contactImportTask);
      t.start();

    }
  }
}
