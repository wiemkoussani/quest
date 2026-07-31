package com.africinvest.erp.service.Financial;

import com.africinvest.erp.dto.financial.FinancialAnalysis;
import com.africinvest.erp.dto.financial.FinancialAnalysisResultDto;
import com.africinvest.erp.dto.financial.FinancialDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;

import java.util.List;

public interface IFinancialService {

  public FinancialDto getFinancialById(Long id);

  public List<FinancialAnalysisResultDto> getFinancialAnalysis(FinancialAnalysis financial);


  public FinancialDto saveFinancials(Long id, FinancialDto financials)
      throws DealNotFoundException, CompanyNotFoundException;

  public List<FinancialDto> getDealCompanyFinancials(Long dealId)
      throws DealNotFoundException, CompanyNotFoundException;

  public void deleteFinancial(Long id);

  List<FinancialDto> getCompanyFinancials(Long companyId) throws CompanyNotFoundException;

  FinancialDto saveFinancialsByCompany(Long id, FinancialDto financialDto)
      throws CompanyNotFoundException;
}
