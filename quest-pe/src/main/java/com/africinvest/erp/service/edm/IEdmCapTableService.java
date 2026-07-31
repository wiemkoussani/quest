package com.africinvest.erp.service.edm;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;

public interface IEdmCapTableService {

  void saveCapTableDocument(Long companyid, Long documentId);

  void deleteCapTableDocument(Long companyid, Long documentId);

  ResultListWrapper<DocumentDto> getCaptableDocumentsPage(Long companyId, Integer revisionId)
      throws DealNotFoundException;

}
