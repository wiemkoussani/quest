package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.CoInvestor;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CoInvestorRepository extends GenericDeleteRepository<CoInvestor, Long>,
    RevisionRepository<CoInvestor, Long, Integer> {

  public void deleteByCompany_Id(Long companyId);
}
