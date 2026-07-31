package com.africinvest.erp.repository.investor;

import com.africinvest.erp.domain.investor.BenificialOwner;
import com.africinvest.erp.domain.investor.KYCInvestor;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface BenificialOwnerRepository extends GenericDeleteRepository<BenificialOwner, Long>,
    RevisionRepository<BenificialOwner, Long, Integer> {

  public void deleteByKycInvestor(KYCInvestor kycInvestor);

}
