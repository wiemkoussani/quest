package com.africinvest.erp.controller.edm;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.document.DocumentSourceDto;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.dto.document.EdmCategoryDto;
import com.africinvest.erp.dto.document.EdmFieldsDto;
import com.africinvest.erp.dto.fund.FundDocumentDto;
import com.africinvest.erp.exception.ContactNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.edm.IEdmFundDocumentsService;
import com.africinvest.erp.service.edm.IEdmInvestorPortalService;
import com.africinvest.erp.service.edm.IEdmService;
import java.io.IOException;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/edm")
public class EdmController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IEdmService edmService;
  private final IDocumentService documentService;
  private final IEdmInvestorPortalService edmInvestorPortalService;
  private final IEdmFundDocumentsService edmFundDocumentService;

  @PostMapping(value = "/documents/{relatedEntityId}/{dealId}")
  public ResponseEntity<ResultListWrapper<DocumentDto>> getCompanyDealDocumentsByEntity(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "isEsgDocument", required = false, defaultValue = "false") boolean isEsgDocument,
      @RequestBody DocumentsFilterDto filter,
      @PathVariable Long relatedEntityId,
      @PathVariable Long dealId) throws DealNotFoundException {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        edmFundDocumentService.getCompanyDealDocumentsPageByEntity(filter, pageRequest, specificationConfig, relatedEntityId, isEsgDocument,
            dealId,
            null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/documents/{relatedEntityId}/{dealId}/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<DocumentDto>> getCompanyDealDocumentsByEntityAtSpecificRevision(
      @RequestParam(name = "isEsgDocument", required = false, defaultValue = "false") boolean isEsgDocument,
      @PathVariable Long relatedEntityId, @PathVariable Long dealId,
      @PathVariable Integer revisionId) throws DealNotFoundException {
    return new ResponseEntity<>(
        edmFundDocumentService.getCompanyDealDocumentsByEntity(relatedEntityId, isEsgDocument, dealId, revisionId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/documents/{relatedEntityId}")
  public ResponseEntity<ResultListWrapper<DocumentDto>> getCompanyDealDocumentsByEntity(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "isEsgDocument", required = false, defaultValue = "false") boolean isEsgDocument,
      @RequestBody DocumentsFilterDto filter,
      @PathVariable Long relatedEntityId) throws DealNotFoundException {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        edmFundDocumentService.getCompanyDealDocumentsPageByEntity(filter, pageRequest, specificationConfig, relatedEntityId, isEsgDocument,
            null,
            null),
        HttpStatus.OK);
  }

  @GetMapping(value = "/documents/{relatedEntityId}/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<DocumentDto>> getCompanyDealDocumentsByEntityAtSpecificRevision(
      @RequestParam(name = "isEsgDocument", required = false, defaultValue = "false") boolean isEsgDocument,
      @PathVariable Long relatedEntityId,
      @PathVariable Integer revisionId) throws DealNotFoundException {
    return new ResponseEntity<>(
        edmFundDocumentService.getCompanyDealDocumentsByEntity(relatedEntityId, isEsgDocument, null, revisionId), HttpStatus.OK);
  }

  @DeleteMapping(value = "/documents/{documentId}")
  public void deleteDocumentById(@PathVariable Long documentId) {
    try {
      edmService.removeDocument(documentId);
    } catch (DocumentNotFoundException e) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e);
    }
  }


  @PostMapping(value = "/documents/filter")
  public ResponseEntity<ResultListWrapper<DocumentDto>> getDocumentByPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "docDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody DocumentsFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        edmFundDocumentService.getFundDocumentPage(filter, pageRequest, specificationConfig), HttpStatus.OK);
  }

  @PostMapping(value = "/documents/global-filter")
  public ResponseEntity<ResultListWrapper<FundDocumentDto>> getDocuments(
      @RequestBody DocumentsFilterDto filters) {
    return new ResponseEntity<>(
        edmInvestorPortalService.getFundDocuments(filters),
        HttpStatus.OK);
  }

  @GetMapping(value = "/categories")
  public ResponseEntity<List<EdmCategoryDto>> getFundsDocumentFolderTree() {
    return new ResponseEntity<>(edmInvestorPortalService.getCategories(),
        HttpStatus.OK);
  }

  @PostMapping(value = "/documents/download")
  public @ResponseBody ResponseEntity<Void> downloadDocuments(HttpServletRequest request,
      HttpServletResponse response, @RequestBody ArrayList<Long> ids)
      throws IOException {
    documentService.downloadDocuments(request, response, ids);
    return new ResponseEntity<>(HttpStatus.OK);
  }


  @PutMapping(value = "/documents")
  public ResponseEntity<DocumentDto> updateDocument(
      @RequestParam(name = "isEsgDocument", required = false, defaultValue = "false") boolean isEsgDocument,
      @RequestParam(name = "isVersion", required = false, defaultValue = "false") boolean isVersion,
      @RequestBody DocumentDto doc) {
    return new ResponseEntity<>(edmService.updateDocument(doc, isEsgDocument, null, isVersion),
        HttpStatus.OK);
  }

  @PutMapping(value = "/documents/{dealId}")
  public ResponseEntity<DocumentDto> updateDealDocument(
      @RequestParam(name = "isEsgDocument", required = false, defaultValue = "false") boolean isEsgDocument,
      @RequestBody DocumentDto doc, @PathVariable Long dealId) {
    return new ResponseEntity<>(
        edmService.updateDocument(doc, isEsgDocument, dealId, false),
        HttpStatus.OK);
  }


  @PostMapping(value = "/quest/documents")
  public ResponseEntity<ResultListWrapper<DocumentDto>> getAllDocumentByPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "docDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody DocumentsFilterDto filter) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        edmService.getDocumentPage(filter, pageRequest, specificationConfig), HttpStatus.OK);

  }
  @PostMapping(value = "/quest/documents/statusNotError")
  public ResponseEntity<ResultListWrapper<DocumentDto>> getDocumentPageByStatusNotError(
          @RequestParam(name = "page", required = false, defaultValue = "1") int page,
          @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
          @RequestParam(name = "sortField", required = false, defaultValue = "docDate") String sortField,
          @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
          @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
          @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
          @RequestBody DocumentsFilterDto filter) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
            groupByField, searchTerm);
    return new ResponseEntity<>(
            edmService.getDocumentPageByStatusNotError(filter, pageRequest, specificationConfig), HttpStatus.OK);

  }

  @GetMapping(value = "/quest/documents/ids")
  public ResponseEntity<List<Long>> getAccessibleDocuments(){
    return ResponseEntity.ok(edmService.getAccessibleDocumentIds());
  }

  @PostMapping(value = "/documents/{docId}/contacts/{entityId}")
  public ResponseEntity<Void> saveContactDocument(@PathVariable Long entityId,
      @PathVariable Long docId) throws ContactNotFoundException {
    edmService.saveContactDocument(entityId, docId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/documents/{docId}/fund/{entityId}")
  public ResponseEntity<Void> saveFundDocument(@PathVariable Long entityId, @PathVariable Long docId) {
    edmService.saveFundDocument(entityId, docId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/{entityId}/missionRequest/{docId}")
  public ResponseEntity<Void> saveMissionRequestDocument(@PathVariable Long entityId,
      @PathVariable Long docId) {
    edmService.saveMissionRequestDocument(entityId, docId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping("/{entityId}/grantRequest/{docId}/{status}")
  public ResponseEntity<Void> saveGrantRequestDocument(@PathVariable Long entityId,
      @PathVariable Long docId,
      @PathVariable String status) {
    edmService.saveGrantRequestDocument(entityId, docId, status);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/{entityId}/mission/{docId}")
  public ResponseEntity<Void> saveMissionDocument(@PathVariable Long entityId,
      @PathVariable Long docId) {
    edmService.saveMissionDocument(entityId, docId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping("/permission/{id}")
  public long getDocumentPermissionLevel(@PathVariable Long id) {
    return edmService.getDocumentPermissionLevel(id);
  }

  @PostMapping(value = "/documents/sources")
  public ResponseEntity<List<DocumentSourceDto>> getDocumentsSources(@RequestBody DocumentSourceDto documentSourceDto) {
    return new ResponseEntity<>(edmService.getDocumentsSources(documentSourceDto), HttpStatus.OK);
  }

  @GetMapping(value = "/documents/sources/all")
  public ResponseEntity<List<DocumentSourceDto>> getAllDocumentsSources() {
    return new ResponseEntity<>(edmService.geAllDocumentsSources(), HttpStatus.OK);
  }

  @GetMapping("/documents/{documentId}/ai-autofill")
  public ResponseEntity<EdmFieldsDto> autoFillEdmFields(
      @PathVariable Long documentId,
      Principal principal
  ) {
    return ResponseEntity.ok(documentService.autoFillEdmFields(documentId, principal));
  }

}
