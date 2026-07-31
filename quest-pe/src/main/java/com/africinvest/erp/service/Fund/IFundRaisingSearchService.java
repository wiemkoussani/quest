package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fundRaising.FundRaisingColumnFilter;
import com.africinvest.erp.dto.fundRaising.FundRaisingDto;

import java.util.List;

public interface IFundRaisingSearchService {

  public List<String> getFundRaisingName();

  public List<String> getInvestor();

  public List<String> getProbabilityOfClosing();

  public List<String> getFundRaisingStatus();

  public ResultListWrapper<FundRaisingDto> getFilteredFundRaising(FundRaisingColumnFilter filter,
      int page,
      int itemPerPage);


}
