package com.africinvest.erp.controller.edm;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.dto.importExcel.MatchingInfoDto;
import com.africinvest.erp.dto.importExcel.SheetColumnDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.exception.NotAllowedFileContentType;
import com.africinvest.erp.service.importExcel.IDynamicFileImport;
import com.africinvest.erp.service.importExcel.IImportService;
import com.africinvest.utils.ImportUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/import")
public class ImportFileController {

  private static final ArrayList<String> excelExtensions = new ArrayList<>(
      Arrays.asList("xls", "xlsx"));
  private final SessionBean session;
  private final IImportService importService;
  private final IDynamicFileImport dynamicFileImport;


  //check permissions
  @PostMapping(value = "/files")
//    @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<Long> saveImportedFile(MultipartHttpServletRequest request)
      throws IllegalStateException, IOException, NotAllowedFileContentType {
    MultipartFile mpf = request.getFile(request.getFileNames().next());
    assert mpf != null;
    String originalFilename = mpf.getOriginalFilename();
    if (importService.checkFileInvalidFormatsAndSendNotification(excelExtensions, originalFilename,
        session.getUser())) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
    DocumentDto documentDto = importService.saveImportedFile(mpf, originalFilename);
    return new ResponseEntity<>(documentDto.getId(), HttpStatus.OK);
  }

  @PostMapping(value = "/templates")
  @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<Long> saveGeneratedTemplate(
      MultipartHttpServletRequest request) throws IllegalStateException, IOException {
    Iterator<String> itr = request.getFileNames();
    Long id = Long.valueOf(request.getParameter("id"));
    while (itr.hasNext()) {
      String fileName = itr.next();
      MultipartFile mpf = request.getFile(fileName);
      id = importService.updateFile(mpf, id);
    }
    return new ResponseEntity<>(id, HttpStatus.OK);
  }

  @GetMapping(value = "/files/sheets-and-columns/{id}")
//    @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<SheetColumnDto> getSheetsAndColumnsFromFile(
      @PathVariable Long id)
      throws IllegalStateException, IOException, InvalidFormatException {
    InputStream fileInputStream = importService.getFileInputStream(id);
    SheetColumnDto sheetColumnDto = dynamicFileImport.getSheetsAndColumnsFromFile(fileInputStream, 0);
    return new ResponseEntity<>(sheetColumnDto, HttpStatus.OK);
  }

  @PostMapping(value = "/templates/files")
//    @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<DocumentDto> getTemplateFromFile(
      @RequestBody MatchingInfoDto matchingInfoDto)
      throws IllegalStateException, IOException, DocumentNotFoundException, InvalidFormatException, InterruptedException {
    InputStream fileInputStream = importService.getFileInputStream(matchingInfoDto.getFileId());
    DocumentDto generatedTemplate = dynamicFileImport.generateTemplateFromFile(
        Objects.requireNonNull(ImportTypeEnum.get(matchingInfoDto.getType())), fileInputStream,
        matchingInfoDto.getTemplateId(), (String) ImportUtils.getImportInfo(
            Objects.requireNonNull(ImportTypeEnum.get(matchingInfoDto.getType())),
            ImportInfoEnum.SHEET_NAME), matchingInfoDto.getSelectedSheets(),
        matchingInfoDto.getSelectedFileColumns(), matchingInfoDto.getSelectedTemplateColumns());
    return new ResponseEntity<>(generatedTemplate, HttpStatus.OK);
  }

  @PostMapping(value = "/files/rows-excess")
//    @PreAuthorize(value = "hasPermission(#user,'importContactsFromExcel')")
  public @ResponseBody ResponseEntity<DocumentDto> sendFileExcessRowsNotification(
      @RequestBody MatchingInfoDto matchingInfoDto)
      throws IllegalStateException, IOException, InvalidFormatException {
    AIUser currentUser = session.getUser();
    InputStream fileInputStream = importService.getFileInputStream(matchingInfoDto.getFileId());
    dynamicFileImport.sendFileExcessRowsNotification(
        Objects.requireNonNull(ImportTypeEnum.get(matchingInfoDto.getType())), fileInputStream,
        matchingInfoDto.getSelectedSheets(), currentUser);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/name/{id}")
  public @ResponseBody ResponseEntity<String> getFileName(@PathVariable Long id) {
    String fileName = importService.getFileName(id);
    return new ResponseEntity<>(fileName, HttpStatus.OK);
  }

  @DeleteMapping(value = "/files/{fileId}/templates/{templateId}")
  public @ResponseBody ResponseEntity<Void> deleteImportFiles(@PathVariable("fileId") Long fileId,
      @PathVariable("templateId") Long templateId) {
    importService.deleteImportFiles(fileId, templateId);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
