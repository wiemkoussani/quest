package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundExportFto;

public interface IFundExportWithVisibilityService {
  DocumentDto exportFunds(
      int page,
      int itemPerPage,
      String sortField,
      String order,
      String groupByField,
      String searchTerm,
      FundExportFto fundExportFto,
      Long calculationDate);
}
