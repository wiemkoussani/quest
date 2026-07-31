package com.africinvest.erp.service.Investor;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.InvestorColumnFilter;
import com.africinvest.erp.dto.investor.InvestorGridDto;

import java.util.List;

public interface IInvestorSearchService {
  ResultListWrapper<InvestorGridDto> getFilteredInvestors(InvestorColumnFilter filter, int page);


  List<String> getInstitutionNames();

  List<String> getAdress();

  List<String> getAbout();

}
