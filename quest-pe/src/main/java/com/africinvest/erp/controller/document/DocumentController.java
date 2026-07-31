package com.africinvest.erp.controller.document;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.edm.IEdmService;
import java.util.List;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/documents")
public class DocumentController {

  private final IEdmService edmService;
  private final IDocumentService documentService;

  @PostMapping(value = "/staging/{docId}")
  public ResponseEntity<Void> removeStagingTagFromDocument(@PathVariable Long docId) {
    documentService.removeStagingTagFromDocument(docId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @Transactional
  @PutMapping("/{documentId}/versions/{versionId}")
  public ResponseEntity<DocumentDto> addVersionToDocument(@PathVariable Long documentId,
      @PathVariable Long versionId) {
    return new ResponseEntity<>(documentService.addVersionToDocument(documentId, versionId),
        HttpStatus.OK);
  }

  @GetMapping("/versions/{documentId}")
  public ResponseEntity<List<DocumentDto>> getDocumentVersionList(
      @PathVariable Long documentId) {
    return new ResponseEntity<>(documentService.getDocumentVersionList(documentId), HttpStatus.OK);
  }
}
