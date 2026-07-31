package com.africinvest.erp.service.Fund;

import com.africinvest.erp.dto.fundRaising.FundShareholdingChartDTO;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

public interface IFundShareholdingChartService {

  @Transactional
  List<FundShareholdingChartDTO> getFundShareholdingChartByFundIdAndInvestorName(Long id, String investorName,
                                                                                 Integer revisionId, Date calculationDate);

  public List<FundShareholdingChartDTO> getFundShareholdingChartByFundId(Long fundId,
                                                                         Integer revisionId, Date date);
}
