package com.africinvest.erp.service.document;

import com.africinvest.erp.domain.ai.chatbot.conversation.IdReferenceDTO;
import com.africinvest.erp.domain.chat.MessageDocument;
import com.africinvest.erp.domain.document.AiStatus;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.AiDocumentDTO;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.document.EdmFieldsDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.exception.ExcessFileSize;
import com.africinvest.erp.exception.NotAllowedFileContentType;
import java.io.IOException;
import java.io.InputStream;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

public interface IDocumentService {

  InputStream getInputStreamFromDocument(Document document);

  DocumentDto uploadDocument(MultipartHttpServletRequest request, HttpServletResponse response, Boolean isPrivate)
      throws IOException, NotAllowedFileContentType, ExcessFileSize;

  DocumentDto uploadDocument(MultipartHttpServletRequest request, HttpServletResponse response, Boolean isPrivate, boolean isAsync)
      throws IOException, NotAllowedFileContentType, ExcessFileSize;

  Document processUploadedDocument(MultipartFile mpf, Boolean isPrivate)
      throws IOException, NotAllowedFileContentType;

  Document createDocument(String name, String uniqueName, String documentName, String filePath, MultipartFile mpf, Workbook workbook,
      AIUser owner,
      boolean isPrivate, boolean staging) throws IOException;

  Document updateDocument(Document document, MultipartFile file) throws IOException;

  List<Document> saveDocuments(List<Document> documents);

  List<DocumentDto> uploadMultipleDocuments(MultipartHttpServletRequest request,
      HttpServletResponse response, Boolean isPrivate)
      throws IOException, NotAllowedFileContentType;

  void downloadDocument(HttpServletRequest request, HttpServletResponse response,
      Long documentId) throws DocumentNotFoundException;

  void downloadDocuments(HttpServletRequest request, HttpServletResponse response,
      ArrayList<Long> ids) throws IOException;

  void removeDocument(Long documentId) throws DocumentNotFoundException;

  DocumentDto addVersionToDocument(Long documentId, Long versionId);

  List<DocumentDto> getDocumentVersionList(Long DocumentId);

  void removeStagingTagFromDocument(Long id);

  void setDocumentSource(Long id, DocumentSource source);

  Document removeStagingTagFromDocument(DocumentDto documentDto);

  Document removeStagingTagFromDocument(Document document);

  void removeStagingTagFromDocumentNoSave(Document document);

  void removeStagingTagFromDocuments(List<Document> documents);

  void removeStagingTagFromDocumentDtos(List<DocumentDto> documentDtos);

  void removeStagingTagFromMessageDocuments(Set<MessageDocument> messageDocuments);

  Document cloneDtoDocument(DocumentDto documentDto);

  void updateDocumentSource(Long documentId, DocumentSource documentSource);

  EdmFieldsDto autoFillEdmFields(Long documentId,  Principal principal);

  String getDocumentReferenceById(Long documentId);
  Document getDocumentById(Long documentId);

  String updateDocumentReference(Document document, String documentReference);

  void finalizeCustomFieldDocuments(List<DocumentDto> documentDtos, String moduleName, String sectionName);
  Page<AiDocumentDTO> getDocumentsByStagingIsFalseAndPrivateIsFalse(PageRequest of);

  List<String> getDocumentReferencesByStagingIsFalseAndPrivateIsFalse();

  void updateAllRefAndStatusByIds(List<IdReferenceDTO> uploadedIdToRef, AiStatus success);

  void updateAllStatusByIds(Set<Long> ids, AiStatus aiStatus);

  Document updateAiStatus(Long id, AiStatus aiStatus);

  Document updateDocumentReferenceAndStatus(Long id, String reference, AiStatus aiStatus);

  List<String> getDocumentReferencesByIds(List<Long> documentIds);
}