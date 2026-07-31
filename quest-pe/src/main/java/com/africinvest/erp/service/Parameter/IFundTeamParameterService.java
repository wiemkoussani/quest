package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.deal.DealTeamParametersDto;

public interface IFundTeamParameterService {
  DealTeamParametersDto getFundTeamParameters(Long fundId);

}
