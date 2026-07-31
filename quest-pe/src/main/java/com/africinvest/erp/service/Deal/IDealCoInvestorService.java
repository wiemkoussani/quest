package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.company.CoInvestorDto;
import com.africinvest.erp.agentic.model.deal.CoInvestorModelDTO;

import jakarta.transaction.Transactional;
import java.util.Set;

public interface IDealCoInvestorService {

  @Transactional
  CoInvestorDto saveCoInvestorByDeal(Long entityId, CoInvestorDto coInvestor);


  /**
   * Retrieves co-investors associated with a deal.
   *
   * @param entityId   the ID of the deal
   * @param revisionId (optional) revision number for historical lookup; can be null
   * @return a set of {@link CoInvestorDto} representing the deal's co-investors
   */
  @Transactional
  Set<CoInvestorDto> getCoInvestorsListByDeal(Long entityId, Integer revisionId);

  Set<CoInvestorModelDTO> getCoInvestorsModelListByDeal(Long entityId, Integer revisionId) ;

}
