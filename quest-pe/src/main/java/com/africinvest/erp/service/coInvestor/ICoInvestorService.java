package com.africinvest.erp.service.coInvestor;

import com.africinvest.erp.dto.company.CoInvestorDto;

import java.util.Set;

public interface ICoInvestorService {

  public void deleteCoInvestor(Long id);

  CoInvestorDto saveCoInvestorByEntity(Long entityId, CoInvestorDto coInvestor,
                                       boolean... throughDeal);

  /**
   * Retrieves the set of co-investors associated with a company.
   * <p>
   * The company can be retrieved either directly or through a deal,
   * and optionally at a specific revision if revisionId is provided.
   * </p>
   *
   * @param entityId   the ID of the company or deal entity
   * @param revisionId (optional) the revision number for historical lookup; can be null
   * @param throughDeal (optional) if true, the company is retrieved via a deal; defaults to false
   * @return a set of {@link CoInvestorDto} representing the co-investors of the company
   */
  Set<CoInvestorDto> getCoInvestorsListByEntity(Long entityId, Integer revisionId,
                                                boolean... throughDeal);
}
