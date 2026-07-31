package com.africinvest.erp.service.Investor;

import com.africinvest.erp.dto.investor.KYCInvestorDto;

public interface IInvestorVehicleProfileService {

  KYCInvestorDto saveKYCInvestorVehicle(KYCInvestorDto dto, Long investorVehicleId);

  KYCInvestorDto getKYCInvestorVehicle(Long investorId, Integer revisionNumber);
//  void deleteKYCDocument(Long investorId, Long documentId) throws InvestorNotFoundException;

}
