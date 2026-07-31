package com.africinvest.erp.service.edm;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.document.DocumentSourceDto;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.dto.document.EdmCategoryDto;
import com.africinvest.erp.exception.ContactNotFoundException;
import com.africinvest.erp.exception.DocumentNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

public interface IEdmService {

  void removeDocument(Long documentId) throws DocumentNotFoundException;

  DocumentDto saveDocument(DocumentDto docDto, boolean isEsgDocument, Long dealId, boolean isVersion);

  DocumentDto updateDocument(DocumentDto docDto, boolean isEsgDocument, Long dealId, boolean isVersion);

  void saveContactDocument(Long contactId, Long documentId) throws ContactNotFoundException;

  void saveFundDocument(Long fundId, Long documentId);

  void saveMissionRequestDocument(Long requestId, Long documentId);

  void saveMissionDocument(Long missionId, Long documentId);

  @Transactional
  void saveGrantRequestDocument(Long grantId, Long documentId, String status);

  @Transactional
  void saveGrantRequestDocuments(Long grantId, List<Long> documentIds, String status);

  Document saveGrantOrderDocumentFromPath(Long grantId, String pdfDataAsString, String fileName, String grantType, Double rising,
      Long taskId);

  List<Long> getAccessibleDocumentIds();

  /**
   * Retrieves a paginated list of documents based on the given filter and access rights.
   *
   * @param filter the filter criteria to apply
   * @param page the pagination information (page number, size, sort)
   * @param specificationConfig configuration for searchable fields and sorting
   * @return a ResultListWrapper containing total count and the list of DocumentDto
   */
  @Transactional
  ResultListWrapper<DocumentDto> getDocumentPage(DocumentsFilterDto filter, PageRequest page,
                                                 SpecificationConfig specificationConfig);

  @Transactional
  ResultListWrapper<DocumentDto> getDocumentPageByStatusNotError(DocumentsFilterDto filter, PageRequest page,
                                                                 SpecificationConfig specificationConfig);

  @Transactional
  List<Document> getDocuments(DocumentsFilterDto filter);

  ResultListWrapper<DocumentDto> findByContact(Long id, Integer revisionNumber);

  ResultListWrapper<DocumentDto> findByContactPage(DocumentsFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long id, Integer revisionNumber);

  ResultListWrapper<DocumentDto> findDocumentsPageByRequest(DocumentsFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long id);

  ResultListWrapper<DocumentDto> findDocumentsPageByMission(DocumentsFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long id);

  ResultListWrapper<DocumentDto> findDocumentsPageByGrant(Long id);

  List<DocumentDto> findGrantOrderByRequestId(Long id);

  List<Document> uploadDocumentFromGrantPath(String ftiUploadPath, List<String> filesNames) throws IOException;

  List<EdmCategoryDto> saveCategories(List<EdmCategoryDto> foldersDto);

  void deleteCategory(Long id);

  void dissociateDocumentRelatedToByAESId(Long relatedToId);

  Document updateDocumentData(Document document, DocumentDto docDto);

  Long getDocumentPermissionLevel(Long id);

  List<DocumentSourceDto> getDocumentsSources(DocumentSourceDto documentSourceDto);

  List<DocumentSourceDto> geAllDocumentsSources();
}
