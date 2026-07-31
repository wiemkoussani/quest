package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.dto.deal.BasicDealDetailsDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;

import java.util.Date;

public interface IDealPortalService {

  public DealDetailsDto getPortalDealDetails(Long id) throws DealNotFoundException;

  public PortfolioPerformanceSimulation getDealPerformanceSimulation(Long dealId, Date date,
                                                                     int fcy)
      throws IllegalStatementException;


  public BasicDealDetailsDto getPortalMainDealDetails(Long dealId) throws DealNotFoundException;

}
