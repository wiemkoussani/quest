package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.DocumentNotFoundException;

public interface IFicheESGExportService {

  public DocumentDto exportFicheESGByDeal(Long dealId)
      throws DocumentNotFoundException, CompanyNotFoundException, DealNotFoundException;
}
