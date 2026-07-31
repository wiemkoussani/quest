package com.africinvest.erp.service.impl.impactData;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.impactData.ImpactBanking;
import com.africinvest.erp.domain.impactData.ImpactClassic;
import com.africinvest.erp.domain.impactData.ImpactData;
import com.africinvest.erp.domain.impactData.ImpactInsurance;
import com.africinvest.erp.dto.impactData.ImpactPortalDto;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.service.impactData.IImpactDataPortfolioPortalService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ImpactDataPortfolioPortalServiceImpl implements IImpactDataPortfolioPortalService {

  private final DealRepository dealRepository;

  @Override
  @Transactional
  public List<ImpactPortalDto> getImpacts(Long dealId) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    List<ImpactPortalDto> impactsListDto = new ArrayList<>();
    if (deal.getCompany().getImpacts() != null) {
      List<ImpactData> impacts = new ArrayList<>();
      for (ImpactData impact : deal.getCompany().getImpacts()) {
        if (impact.getFinancialSector().getValue()
            .equalsIgnoreCase(deal.getCompany().getFinancialESGSector().getValue())) {
          impacts.add(impact);
        }
      }
      if (!impacts.isEmpty()) {
        if (deal.getCompany().getFinancialESGSector().getValue().equalsIgnoreCase("Classic")) {
          for (ImpactData impactData : impacts) {
            ImpactClassic classicImpact = (ImpactClassic) impactData;
            ImpactPortalDto impact = new ImpactPortalDto();
            impact.setNbOfEmployees(classicImpact.getNumberOfDirectJobs());
            impact.setNbOfEmployedWomen(classicImpact.getNumberOfWomenEmployed());
            impact.setYear(classicImpact.getYear());
            impactsListDto.add(impact);
          }
        } else if (deal.getCompany().getFinancialESGSector().getValue()
            .equalsIgnoreCase("Banking")) {
          for (ImpactData impactData : impacts) {
            ImpactBanking bankingImpact = (ImpactBanking) impactData;
            ImpactPortalDto impact = new ImpactPortalDto();
            impact.setNbOfEmployees(bankingImpact.getNumberOfFullTimeEmployees());
            impact.setNbOfEmployedWomen(bankingImpact.getNumberOfFullTimeFemaleEmployees());
            impact.setYear(bankingImpact.getYear());
            impactsListDto.add(impact);
          }
        } else if (deal.getCompany().getFinancialESGSector().getValue()
            .equalsIgnoreCase("Insurance")) {
          for (ImpactData impactData : impacts) {
            ImpactInsurance insuranceImpact = (ImpactInsurance) impactData;
            ImpactPortalDto impact = new ImpactPortalDto();
            impact.setNbOfEmployees(insuranceImpact.getNumberOfFullTimeEmployees());
            impact.setNbOfEmployedWomen(insuranceImpact.getNumberOfFullTimeFemaleEmployees());
            impact.setYear(insuranceImpact.getYear());
            impactsListDto.add(impact);
          }
        }
      }
    }
    return impactsListDto;
  }
}
