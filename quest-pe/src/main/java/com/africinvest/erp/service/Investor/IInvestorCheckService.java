package com.africinvest.erp.service.Investor;

import java.util.Map;

public interface IInvestorCheckService {

  Boolean checkUpdateOperationAccessForCurrentUser(Long investorId);

  Boolean isInvestorOwnerUpdatable(Long investorId);

  Boolean checkShortNameExistence(String companyShortName);

  Boolean checkInstitutionExistence(String companyShortName);

  Boolean checkInvestorNameExistence(String companyName);

  Map<String, Boolean> verifyShareholdingVehicleExistence(Long vehicleId);

  Boolean verifyInvestorEntityExistence(Long id);
}
