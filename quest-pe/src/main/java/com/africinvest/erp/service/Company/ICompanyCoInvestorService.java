package com.africinvest.erp.service.Company;

import com.africinvest.erp.dto.company.CoInvestorDto;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Set;

public interface ICompanyCoInvestorService {

  @Transactional
  CoInvestorDto saveCoInvestorByCompany(Long entityId, CoInvestorDto coInvestor);

  /**
   * Retrieves co-investors of a company.
   *
   * @param entityId   the ID of the company
   * @param revisionId (optional) revision number for historical lookup; can be null
   * @return a set of {@link CoInvestorDto} representing the company's co-investors
   */
  @Transactional
  Set<CoInvestorDto> getCoInvestorsListByCompany(Long entityId, Integer revisionId);

  List<CoInvestorDto> getDeletedCompanyCoInvestors(Long companyId, Integer revisionNumber);
}
