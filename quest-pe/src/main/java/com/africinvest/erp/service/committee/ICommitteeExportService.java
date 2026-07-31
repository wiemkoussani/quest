package com.africinvest.erp.service.committee;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.committee.CommitteeExportDto;

public interface ICommitteeExportService {
  DocumentDto exportCommittee(
      SpecificationConfig specificationConfig, CommitteeExportDto committeeExportDto);
}
