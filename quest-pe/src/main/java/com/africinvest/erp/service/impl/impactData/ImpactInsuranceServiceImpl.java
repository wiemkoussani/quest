package com.africinvest.erp.service.impl.impactData;

import com.africinvest.erp.converters.mappers.ImpactDataMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.impactData.ImpactData;
import com.africinvest.erp.domain.impactData.ImpactInsurance;
import com.africinvest.erp.dto.impactData.ImpactInsuranceDto;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.impactData.ImpactBankingRepository;
import com.africinvest.erp.repository.impactData.ImpactClassicRepository;
import com.africinvest.erp.repository.impactData.ImpactDataRepository;
import com.africinvest.erp.repository.impactData.ImpactInsuranceRepository;
import com.africinvest.erp.service.impactData.IImpactInsuranceService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImpactInsuranceServiceImpl implements IImpactInsuranceService {


  private final ImpactBankingRepository impactBankingRepo;

  private final ImpactDataRepository impactDataRepo;

  private final ImpactInsuranceRepository impactInsuranceRepo;

  private final ImpactClassicRepository impactClassicRepo;

  private final ImpactDataMapper impactDataMapper;

  private final CompanyRepository companyRepo;

  @Override
  @Transactional
  public ImpactInsuranceDto getImpactInsuranceById(Long id) {
    return impactDataMapper.impactInsuranceToImpactInsuranceDto(
        impactInsuranceRepo.findById(id).orElse(null));
  }

  @Override
  @Transactional
  public ImpactInsuranceDto getComparatorImpactInsurance(Long companyId, Integer year) {
    Company company = companyRepo.findById(companyId).orElse(null);
    ImpactData impactData = new ImpactData();
    for (ImpactData imp : company.getImpacts()) {
      if (imp.getYear().equals(year) && imp.getFinancialSector().getValue()
          .equalsIgnoreCase("insurance")) {
        impactData = imp;
      }
    }
    if (impactData.getId() != null) {
      return impactDataMapper.impactInsuranceToImpactInsuranceDto((ImpactInsurance) impactData);
    } else {
      return null;
    }
  }

}
