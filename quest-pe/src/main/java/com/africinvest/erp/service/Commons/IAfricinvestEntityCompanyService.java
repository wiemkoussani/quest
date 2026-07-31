package com.africinvest.erp.service.Commons;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import java.util.List;

public interface IAfricinvestEntityCompanyService {

  List<CompanyDto> getCompaniesByDealWithActiveFundCashflowAccess(Long fundId);

  List<Deal> getDealWithActiveFundCashflowAccess(Long fundId);

  List<Deal> getDealWithActiveValuationAccess(Long fundId);

  List<AfricinvestEntityDto> getCompaniesByDealWithActiveFeesAccess(Long fundId);

  List<AfricinvestEntityDto> getCompaniesByDealWithActiveLoanAccess(Long fundId);

  List<Deal> geDealWithActiveLoanAccess(Long fundId);

  List<AfricinvestEntityDto> getCompaniesByDealWithActiveReceivableAccess(Long fundId);

  boolean isCompanyAndFundWithActiveFundCashflowAccess(Long fundId, Long companyId);

  List<AfricinvestEntityDto> getInPortfolioDealCompanies(String word);
}
