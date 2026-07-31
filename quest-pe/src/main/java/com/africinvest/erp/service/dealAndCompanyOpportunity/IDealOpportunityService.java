package com.africinvest.erp.service.dealAndCompanyOpportunity;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.deal.DealNameCheckDto;
import com.africinvest.erp.dto.dealAndCompanyOpportunity.DealOpportunityDto;
import com.africinvest.erp.dto.task.StatusHistoryDto;

import java.util.List;

public interface IDealOpportunityService {

  ResultListWrapper<DealDetailsDto> getDealOpportunityBySicarCompany(int page, int itemPerPage);

  DealDetailsDto getRejectedDealOpportunityByRejectedCompany(Long id);

  List<StatusHistoryDto> getDealOpportunityStatusHistory(Long dealId);

  Boolean checkDealOpportunityExistence(DealNameCheckDto dealNameCheckDto);

}
