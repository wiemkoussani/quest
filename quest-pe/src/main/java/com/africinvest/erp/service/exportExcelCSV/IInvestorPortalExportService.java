package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;

import java.io.IOException;
import java.util.Date;

public interface IInvestorPortalExportService {

  public DocumentDto exportPortfolioByInvestorByFundId(Long fundId, Date calculationDate, int lfcy,
                                                       String searchTerm)
      throws IOException, IllegalStatementException;

  public DocumentDto exportShareholdingsByFund(Long fundId, String searchTerm)
      throws DocumentNotFoundException;

  public DocumentDto exportFundsByInvestor(String searchTerm, Date calculationDate) throws DocumentNotFoundException;

}
