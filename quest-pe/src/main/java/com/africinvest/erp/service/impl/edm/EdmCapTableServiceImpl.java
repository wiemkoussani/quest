package com.africinvest.erp.service.impl.edm;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.company.Capitalization;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CapitalizationRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.edm.IEdmCapTableService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EdmCapTableServiceImpl implements IEdmCapTableService {

  private final DocumentRepository documentRepository;
  private final CompanyRepository companyRepository;
  private final CapitalizationRepository capitalizationRepository;
  private final DocumentMapper documentMapper;
  private final AuditUtils auditUtils;
  private final ICompanyService companyService;
  private final IDocumentService documentService;


  @Override
  public ResultListWrapper<DocumentDto> getCaptableDocumentsPage(Long companyid, Integer revisionId)
      throws DealNotFoundException {
    Company company = companyService.findCompanyByEntityIdAndRevisionId(false, companyid, revisionId);
    List<DocumentDto> result = new ArrayList<>();
    if (company.getCapitalization() == null) {
      Long count = (long) result.size();
      return new ResultListWrapper<>(count, result);
    }
    Capitalization capitalization = capitalizationRepository.findById(
        company.getCapitalization().getId()).orElse(null);
    List<Document> documentList = capitalization.getDocuments();
    documentList.stream().forEach(doc -> {
      DocumentDto DocumentDto = documentMapper.documentToDocumentDto(doc);
      result.add(DocumentDto);
    });
    Long count = (long) result.size();
    return new ResultListWrapper<>(count, result);
  }


  @Override
  @Transactional
  public void saveCapTableDocument(Long companyid, Long documentId) {
    Document document = documentRepository.findById(documentId).orElse(null);
    Company company = companyRepository.findById(companyid).orElse(null);
    auditUtils.activateDealAudit(company);
    documentService.removeStagingTagFromDocument(document);
    if (company.getCapitalization() == null) {
      Capitalization capitalization = new Capitalization();
      capitalization.getDocuments().add(document);
      capitalization.setCompany(company);
      capitalizationRepository.save(capitalization);
    } else {
      company.getCapitalization().getDocuments().add(document);
    }
    companyRepository.save(company);
  }


  @Override
  @Transactional
  public void deleteCapTableDocument(Long companyId, Long documentId) {
    Document document = documentRepository.findById(documentId).orElse(null);
    Company company = companyRepository.findById(companyId).orElse(null);
    company.setAuditField(!company.getAuditField());
    companyRepository.save(company);
    auditUtils.activateDealAudit(company);
    company.getCapitalization().getDocuments().remove(document);
    documentRepository.delete(document);
    capitalizationRepository.save(company.getCapitalization());
  }
}
