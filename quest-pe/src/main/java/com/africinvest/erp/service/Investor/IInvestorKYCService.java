package com.africinvest.erp.service.Investor;

import com.africinvest.erp.dto.investor.KYCInvestorDto;
import com.africinvest.erp.exception.InvestorNotFoundException;

public interface IInvestorKYCService {

  KYCInvestorDto getDeletedKYCInvestor(Long id, Integer revisionNumber);

  KYCInvestorDto getKYCInvestor(Long investorId, Integer revisionNumber)
      throws InvestorNotFoundException;
}
