package com.africinvest.erp.controller.edm;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.service.edm.IEdmFundDocumentsService;
import com.africinvest.erp.service.edm.IEdmService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/edm/fund-documents")
public class EdmFundDocumentsController {

  private final IEdmFundDocumentsService edmFundDocumentService;
  private final IEdmService edmService;


  @PutMapping()
  public ResponseEntity<DocumentDto> updateFundDocument(@RequestBody DocumentDto document) {
    return new ResponseEntity<>(edmService.updateDocument(document, false, null, false), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<DocumentDto> saveFundDocument(@RequestBody DocumentDto document) {
    return new ResponseEntity<>(edmService.saveDocument(document, false, null, false),
        HttpStatus.OK);
  }


  @PostMapping(value = "/{id}")
  public ResponseEntity<ResultListWrapper<DocumentDto>> getFundDocumentsByEntity(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody DocumentsFilterDto filter,
      @PathVariable Long id) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        edmFundDocumentService.getFundDocumentsPageByEntity(filter, pageRequest, specificationConfig, id, null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{relatedEntityId}/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<DocumentDto>> getFundDocumentsByEntityAtSpecificRevision(
      @PathVariable Long relatedEntityId, @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
        edmFundDocumentService.getFundDocumentsByEntity(relatedEntityId, revisionId),
        HttpStatus.OK);
  }
}
