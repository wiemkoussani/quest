package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.Date;
import java.util.List;

public interface DealReportingRepository {

  public ResultListWrapper<Deal> findReportingFilteredDeals(List<Long> funds, List<Long> companies,
      List<Long> locations, List<Long> officeInCharge, List<String> status, List<Long> sectors,
      List<Long> operationTypes, boolean includePipelineDeals);

  public ResultListWrapper<Deal> calculateReportingFilteredDeals(List<Long> funds,
      List<Long> companies,
      List<Long> locations, List<Long> officeInCharge, List<String> status, List<Long> sectors,
      List<Long> operationTypes, boolean includePipelineDeals, List<String> investementRanges
      , Date startInvestDate, Date endInvestDate, Date startExitDate, Date endExitDate,
      List<String> eAndsCategory,
      List<String> exitTyes);
}
