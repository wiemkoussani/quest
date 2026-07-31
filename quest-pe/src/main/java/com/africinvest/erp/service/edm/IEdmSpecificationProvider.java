package com.africinvest.erp.service.edm;

import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.repository.specification.DocumentSpecification;

public interface IEdmSpecificationProvider {

  DocumentSpecification getDocumentSpecification(DocumentsFilterDto filter);
}
