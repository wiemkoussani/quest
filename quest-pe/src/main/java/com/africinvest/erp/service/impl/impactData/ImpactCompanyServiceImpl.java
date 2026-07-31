package com.africinvest.erp.service.impl.impactData;

import com.africinvest.erp.converters.mappers.ImpactDataMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.impactData.*;
import com.africinvest.erp.dto.impactData.*;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.impactData.*;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.service.impactData.IImpactCompanyService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImpactCompanyServiceImpl implements IImpactCompanyService {


  private final ParameterRepository parameterRepository;

  private final ImpactDataMapper impactDataMapper;

  private final ImpactDataRepository impactDataRepo;

  private final CompanyRepository companyRepository;

  private final ImpactDataIndicatorValueRepository indicatorValueRepository;

  private final ImpactBankingRepository impactBankingRepo;

  private final ImpactInsuranceRepository impactInsuranceRepo;

  private final ImpactClassicRepository impactClassicRepo;

  private final ImpactAccidentsRepository accidentRepository;

  private final AccidentIndicatorRepository accidentIndicatorRepository;

  private final ImpactDataIndicatorRepository indicatorRepository;

  private final DealRepository dealRepository;

  @Override
  @Transactional
  public ImpactDataDto saveImpacts(ImpactDataDto impacts) throws CompanyNotFoundException {
    Company company = companyRepository.findById(impacts.getCompany().getId()).orElse(null);
    if (company != null) {
      ImpactDataDto result = new ImpactDataDto();
      if (impacts.getFinancialSector().getValue().equalsIgnoreCase("classic")) {
        result = saveImpactClassic(impacts, company);

      } else if (impacts.getFinancialSector().getValue().equalsIgnoreCase("banking")) {

        result = saveImpactBanking(impacts, company);
      } else if (impacts.getFinancialSector().getValue().equalsIgnoreCase("insurance")) {

        result = saveImpactInsurance(impacts, company);
      }
      companyRepository.save(company);

      /// add prev &next
      Long companyId = company.getId();
      Integer year = result.getYear();
      List<Long> listNext = impactDataRepo.findNextImpact(companyId, year);
      List<Long> listPrevious = impactDataRepo.findPreviousImpact(companyId, year);
      if (listNext != null && listNext.size() > 0) {
        result.setNextImpactId(listNext.get(0));
      } else {
        result.setNextImpactId(result.getId());
      }
      if (listPrevious != null && listPrevious.size() > 0) {
        result.setPreviousImpactId(listPrevious.get(0));
      } else {
        result.setPreviousImpactId(result.getId());
      }

      return result;
    } else {
      throw new CompanyNotFoundException();
    }
  }

  public ImpactDataDto saveImpactInsurance(ImpactDataDto impacts, Company company) {
    ImpactDataDto result;
    ImpactInsuranceDto dtoImpact = (ImpactInsuranceDto) impacts;

    ImpactInsurance impact = impactDataMapper.impactInsuranceDtoToImpactInsurance(dtoImpact);
    if (impacts.getId() != null) {
      ImpactData impactDom = impactDataRepo.findById(impacts.getId()).orElse(null);
      impact.setCreationDate(impactDom.getCreationDate());
      impact.setCompany(company);
      if (impactDom instanceof ImpactBanking || impactDom instanceof ImpactClassic) {
        impactDom.setCompany(null);
        company.getImpacts().remove(impactDom);
        impact = impactInsuranceRepo.save(impact);
        company.getImpacts().add(impact);
      } else {
        impact = impactInsuranceRepo.save(impact);
      }
    } else {
      impact.setCreationDate(new Date());
      impact.setCompany(company);
      impact = impactInsuranceRepo.save(impact);
      company.getImpacts().add(impact);
    }
    saveOtherIndicators(impacts, company, impact);
    saveImpactAccidents(impacts, impact);
    impact = impactInsuranceRepo.save(impact);
    result = impactDataMapper.impactInsuranceToImpactInsuranceDto(impact);
    return result;
  }

  public ImpactDataDto saveImpactBanking(ImpactDataDto impacts, Company company) {
    ImpactDataDto result;
    ImpactBankingDto dtoImpact = (ImpactBankingDto) impacts;

    ImpactBanking impact = impactDataMapper.impactBankingDtooImpactBanking(dtoImpact);
    if (impacts.getId() != null) {
      ImpactData impactDom = impactDataRepo.findById(impacts.getId()).orElse(null);
      impact.setCreationDate(impactDom.getCreationDate());
      impact.setCompany(company);
      if (impactDom instanceof ImpactInsurance || impactDom instanceof ImpactClassic) {
        impactDom.setCompany(null);
        company.getImpacts().remove(impactDom);
        impact = impactBankingRepo.save(impact);
        company.getImpacts().add(impact);
      } else {
        impact = impactBankingRepo.save(impact);
      }
    } else {
      impact.setCreationDate(new Date());
      impact.setCompany(company);
      impact = impactBankingRepo.save(impact);
      company.getImpacts().add(impact);
    }
    saveOtherIndicators(impacts, company, impact);
    saveImpactAccidents(impacts, impact);
    impact = impactBankingRepo.save(impact);
    result = impactDataMapper.impactBankingToImpactBankingDto(impact);
    return result;
  }

  public ImpactDataDto saveImpactClassic(ImpactDataDto impacts, Company company) {
    ImpactDataDto result;
    ImpactClassicDto dtoImpact = (ImpactClassicDto) impacts;
    ImpactClassic impact = impactDataMapper.impactClassicDtoToImpactClassic(dtoImpact);
    if (impacts.getId() != null) {
      ImpactData impactDom = impactDataRepo.findById(impacts.getId()).orElse(null);
      impact.setCreationDate(impactDom.getCreationDate());
      impact.setCompany(company);
      if (impactDom instanceof ImpactBanking || impactDom instanceof ImpactInsurance) {
        impactDom.setCompany(null);
        company.getImpacts().remove(impactDom);
        impact = impactClassicRepo.save(impact);
        company.getImpacts().add(impact);
      } else {
        impact = impactClassicRepo.save(impact);
      }
    } else {
      impact.setCreationDate(new Date());
      impact.setCompany(company);
      impact = impactClassicRepo.save(impact);
      company.getImpacts().add(impact);
    }
    saveOtherIndicators(impacts, company, impact);
    impact.getId();
    saveImpactAccidents(impacts, impact);
    impact.getId();

    impact = impactClassicRepo.save(impact);
    result = impactDataMapper.impactClassicToImpactClassicDto(impact);
    return result;
  }

  public void saveImpactAccidents(ImpactDataDto impacts, ImpactData impact) {
    impact.getImpactAccidents().clear();
    for (ImpactAccidentsDto value : impacts.getImpactAccidents()) {
      ImpactAccidents accident = impactDataMapper.impactAccidentsDtoToImpactAccidents(value);
      if (value.getIndicator().getDefaultType() == null) {
        AccidentIndicator accidentIndicator = accidentIndicatorRepository
            .save(
                impactDataMapper.accidentIndicatorDtoToAccidentIndicator(value.getIndicator()));
        accident.setIndicator(accidentIndicator);
      }
      accident = accidentRepository.save(accident);
      impact.getImpactAccidents().add(accident);
    }
  }

  public void saveOtherIndicators(ImpactDataDto impacts, Company company, ImpactData impact) {
    impact.getOtherIndicators().clear();
    for (ImpactDataIndicatorValueDto value : impacts.getOtherIndicators()) {
      ImpactDataIndicatorValue indicatorValue = impactDataMapper.impactDataIndicatorValueDtoToImpactDataIndicatorValue(
          value);
      ImpactDataIndicator indicator = impactDataMapper.impactDataIndicatorDtoToImpactDataIndicator(
          value.getIndicator());
      indicator.setFinancialSector(impact.getFinancialSector());
      if (value.getId() == null) {
        indicatorValue.setCreationDate(new Date());
        indicator.setCompany(company);
      }
      indicator = indicatorRepository.save(indicator);
      indicatorValue.setIndicator(indicator);
      indicatorValue = indicatorValueRepository.save(indicatorValue);
      impact.getOtherIndicators().add(indicatorValue);
    }
  }

  @Override
  @Transactional
  public List<ImpactDataDto> getDealCompanyImpacts(Long dealId)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      if (deal.getCompany() != null) {
        List<ImpactDataDto> result = new ArrayList<ImpactDataDto>();
        if (deal.getCompany().getImpacts() != null) {
          List<ImpactData> impacts = deal.getCompany().getImpacts();
          Collections.sort(impacts,
              (impact1, impact2) -> impact1.getYear() < impact2.getYear() ? 1 : -1);
          for (ImpactData impact : deal.getCompany().getImpacts()) {
            result.add(impactDataMapper.impactDataToImpactDataDto(impact));
          }
        }
        return result;

      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }
  }

  @Override
  @Transactional
  public List<ImpactDataDto> getCompanyImpacts(Long companyId) throws CompanyNotFoundException {
    if (companyId != null) {
      Company company = companyRepository.findById(companyId).orElse(null);
      List<ImpactDataDto> result = new ArrayList<ImpactDataDto>();
      if (company.getImpacts() != null) {
        List<ImpactData> impacts = company.getImpacts();
        Collections.sort(impacts,
            (impact1, impact2) -> impact1.getYear() < impact2.getYear() ? 1 : -1);
        for (ImpactData impact : company.getImpacts()) {
          result.add(impactDataMapper.impactDataToImpactDataDto(impact));
        }
      }
      return result;

    } else {
      throw new CompanyNotFoundException();
    }
  }

  @Override
  public void deleteImpact(Long id) {
    System.out.println("delete impact!!");
    impactDataRepo.deleteById(id);
  }

}
