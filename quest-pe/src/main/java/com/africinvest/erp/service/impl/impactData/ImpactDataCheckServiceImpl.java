package com.africinvest.erp.service.impl.impactData;

import com.africinvest.erp.repository.impactData.ImpactDataRepository;
import com.africinvest.erp.service.impactData.IImpactDataCheckService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImpactDataCheckServiceImpl implements IImpactDataCheckService {

  private final ImpactDataRepository impactDataRepo;

  @Override
  public boolean checkImpactDataExistence(Long dealId, Integer year) {
    return impactDataRepo.countImpactByDealCompanyAndYear(dealId, year) > 0;
  }

  @Override
  public boolean checkCompanyImpactDataExistence(Long companyId, Integer year) {
    return impactDataRepo.countImpactByCompanyAndYear(companyId, year) > 0;
  }

}
