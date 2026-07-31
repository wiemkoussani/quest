package com.africinvest.erp.service.Investor;

import com.africinvest.erp.dto.investor.KYCInvestorDto;
import com.africinvest.erp.exception.InvestorNotFoundException;

public interface IInvestorProfileService {


  KYCInvestorDto saveKYCInvestor(KYCInvestorDto dto, Long investorId)
      throws InvestorNotFoundException;

  KYCInvestorDto saveKYCOwners(KYCInvestorDto dto, Long investorId)
      throws InvestorNotFoundException;

  void deleteKYCOwners(Long investorOwnerId);

  void deleteKYCDocument(Long investorId, Long documentId) throws InvestorNotFoundException;


}
