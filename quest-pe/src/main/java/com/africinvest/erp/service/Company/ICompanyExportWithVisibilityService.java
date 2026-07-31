package com.africinvest.erp.service.Company;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.company.CompanyExportDto;

public interface ICompanyExportWithVisibilityService {
  DocumentDto exportCompany(
      String category,
      String type,
      SpecificationConfig specificationConfig,
      CompanyExportDto companyExportDto);
}
