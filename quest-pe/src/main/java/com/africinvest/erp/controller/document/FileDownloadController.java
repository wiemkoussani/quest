package com.africinvest.erp.controller.document;

import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.document.IDocumentService;
import java.io.IOException;
import java.util.ArrayList;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/erp/files")
public class FileDownloadController {

  private final IDocumentService documentService;


  @PostMapping(value = "/download")
  public @ResponseBody ResponseEntity<Void> downloadMultipleDocuments(HttpServletRequest request,
      HttpServletResponse response, @RequestBody ArrayList<Long> ids)
      throws IOException {
    documentService.downloadDocuments(request, response, ids);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/download/{documentId}")
  public @ResponseBody ResponseEntity<Void> downloadFiles(HttpServletRequest request,
      HttpServletResponse response,
      @PathVariable Long documentId) {
    try {
      documentService.downloadDocument(request, response, documentId);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (DocumentNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }
}
