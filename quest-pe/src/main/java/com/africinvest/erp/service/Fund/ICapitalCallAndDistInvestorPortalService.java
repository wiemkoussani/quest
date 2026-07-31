package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.CapitalCallAndDistDto;

public interface ICapitalCallAndDistInvestorPortalService {

  public ResultListWrapper<CapitalCallAndDistDto> getCapitalCallAndDistByFundId(Long id,
                                                                                int pageNumber,
                                                                                int itemPerPage);

  public ResultListWrapper<CapitalCallAndDistDto> getAllCapitalCallAndDistByFundId(Long id);

}
