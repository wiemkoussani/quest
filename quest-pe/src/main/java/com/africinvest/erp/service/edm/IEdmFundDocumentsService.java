package com.africinvest.erp.service.edm;

import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IEdmFundDocumentsService {
  
  ResultListWrapper<DocumentDto> getFundDocumentsByEntity(Long entityId, Integer revisionId);

  ResultListWrapper<DocumentDto> getFundDocumentsPageByEntity(DocumentsFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long entityId, Integer revisionId);

  ResultListWrapper<DocumentDto> getFundDocumentPage(DocumentsFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig);

  List<DocumentModelDTO> getFundDocumentForModel();

  @Transactional
  ResultListWrapper<DocumentDto> getCompanyDealDocumentsByEntity(Long entityId, boolean isEsgDocument,
      Long dealId, Integer revisionId) throws DealNotFoundException;

  @Transactional
  ResultListWrapper<DocumentDto> getCompanyDealDocumentsPageByEntity(DocumentsFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, Long entityId, boolean isEsgDocument,
      Long dealId, Integer revisionId) throws DealNotFoundException;
}
