package com.africinvest.erp.service.portfolio;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.financial.FinancialAnalysis;
import com.africinvest.erp.dto.financial.FinancialPortalDto;

import java.util.List;

public interface IPortfolioPortalService {

  FinancialPortalDto getFinancials(Long dealId);


  List<CompanyNameDto> getFinancialComparatorCompanies(FinancialAnalysis financialAnalysis);

  List<CompanyNameDto> getPortalFinancialComparatorCompanies(FinancialAnalysis financialAnalysis);


}
