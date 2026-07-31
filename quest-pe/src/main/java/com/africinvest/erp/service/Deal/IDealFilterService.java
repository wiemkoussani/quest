package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.reporting.ReportingFilterDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IDealFilterService {


  @Transactional
  List<Deal> getFilteredDeals(ReportingFilterDto filter);

  @Transactional
  List<Deal> getFilteredDealsIncludingPipeline(ReportingFilterDto filter);
}
