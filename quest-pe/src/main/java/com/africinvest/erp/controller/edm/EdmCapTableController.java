package com.africinvest.erp.controller.edm;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.edm.IEdmCapTableService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/edm/documents/cap-tables")
public class EdmCapTableController {

  private final IEdmCapTableService edmCaptableService;


  @PostMapping(value = "/{entityId}/{docId}")
  public ResponseEntity<Void> saveCapTableDocument(@PathVariable Long entityId,
      @PathVariable Long docId) {
    edmCaptableService.saveCapTableDocument(entityId, docId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @DeleteMapping(value = "/{entityId}/{docId}")
  public ResponseEntity<Void> deleteCapTableDocument(@PathVariable Long entityId,
      @PathVariable Long docId) {
    edmCaptableService.deleteCapTableDocument(entityId, docId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/{entityId}")
  public ResponseEntity<ResultListWrapper<DocumentDto>> getCapTableDocuments(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @PathVariable Long entityId)
      throws DealNotFoundException {
    return new ResponseEntity<>(
        edmCaptableService.getCaptableDocumentsPage(entityId, null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{entityId}/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<DocumentDto>> getCapTableDocumentsAtSpecificRevision(
      @PathVariable Long entityId, @PathVariable Integer revisionId)
      throws DealNotFoundException {
    return new ResponseEntity<>(
        edmCaptableService.getCaptableDocumentsPage(entityId, revisionId),
        HttpStatus.OK);
  }
}
