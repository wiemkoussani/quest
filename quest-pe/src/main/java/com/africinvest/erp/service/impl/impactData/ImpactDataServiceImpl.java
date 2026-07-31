package com.africinvest.erp.service.impl.impactData;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.ImpactDataMapper;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.impactData.ImpactBanking;
import com.africinvest.erp.domain.impactData.ImpactClassic;
import com.africinvest.erp.domain.impactData.ImpactData;
import com.africinvest.erp.domain.impactData.ImpactInsurance;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.financial.FinancialAnalysis;
import com.africinvest.erp.dto.impactData.ImpactAnalysisResultDto;
import com.africinvest.erp.dto.impactData.ImpactDataDto;
import com.africinvest.erp.dto.impactData.ImpactFilter;
import com.africinvest.erp.dto.impactData.ImpactParameters;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.impactData.*;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.impactData.IImpactDataService;
import com.africinvest.utils.CollectionUtils;
import com.africinvest.utils.SpecificationUtilsService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ImpactDataServiceImpl implements IImpactDataService {

  private final ImpactDataRepository impactDataRepo;

  private final ImpactDataMapper impactDataMapper;

  private final SessionBean sessionBean;

  private final IParameterService parameterService;

  private final CompanyRepository companyRepository;

  private final ImpactRepository impactRepository;

  private final ImpactClassicRepository classicRepo;

  private final ImpactBankingRepository bankingRepo;

  private final ImpactInsuranceRepository insuranceRepo;

  private final CompanyMapper companyMapper;

  private final SpecificationUtilsService specificationUtilsService;


  private List<ImpactData> findAllImpactData(PageRequest page) {
    return impactDataRepo.findByOrderByCreationDateDesc(page).getContent();
  }

  @Override
  @Transactional
  public ResultListWrapper<ImpactDataDto> getImpactDataPage(int pageNumber, int itemPerPage) {
    List<ImpactData> impacts = findAllImpactData(PageRequest.of(pageNumber - 1, itemPerPage));
    List<ImpactDataDto> impactDto = new ArrayList<>();
    for (ImpactData impact : impacts) {
      impactDto.add(impactDataMapper.impactDataToImpactDataDto(impact));
    }
    Long count = impactDataRepo.count();
    return new ResultListWrapper<>(count, impactDto);
  }

  @Override
  @Transactional
  public ImpactParameters getImpactParameters() {
    ImpactParameters param = new ImpactParameters();
    param.setCountries(parameterService.getRegions());
    List<Company> companies = CollectionUtils.toList(companyRepository.findInPortfolioCompanies());
    for (Company company : companies) {
      param.getCompanies().add(companyMapper.companyToCompanyNameDto(company));
    }

    return param;
  }

  @Override
  @Transactional
  public ResultListWrapper<ImpactDataDto> getFiltredImpact(ImpactFilter filter, int page,
      int itemsPerPage) {
    List<Long> locationFilter = new ArrayList<>();
    List<Location> locationDataBase = new ArrayList<>();
    List<Long> funds = new ArrayList<>();
    List<Long> companies = new ArrayList<>();
    for (AfricinvestEntityDto dto : filter.getFund()) {
      funds.add(dto.getId());
    }
    for (CompanyDto dto : filter.getCompanies()) {
      companies.add(dto.getId());
    }
    for (LocationDto location : filter.getLocations()) {
      locationFilter.add(location.getId());
    }

    locationFilter = specificationUtilsService.getLocationFilter(locationFilter);

    List<ImpactDataDto> impactsDto = new ArrayList<>();
    ResultListWrapper<ImpactData> impacts = impactRepository.findImpactCustom(filter,
        locationFilter, funds,
        companies, PageRequest.of(page - 1, itemsPerPage), true);
    for (ImpactData impact : impacts.getResults()) {
      impactsDto.add(impactDataMapper.impactDataToImpactDataDto(impact));
    }
    return new ResultListWrapper<>(
        impacts.getCount(),
        impactsDto);
  }

  @Override
  @Transactional
  public ImpactDataDto getImpactDataById(Long id) {
    ImpactDataDto impactDataDto = impactDataMapper.impactDataToImpactDataDto(
        impactDataRepo.findById(id).orElse(null));
    Long companyId = impactDataRepo.findById(id).orElse(null).getCompany().getId();
    Integer year = impactDataRepo.findById(id).orElse(null).getYear();
    List<Long> listNext = impactDataRepo.findNextImpact(companyId, year);
    List<Long> listPrevious = impactDataRepo.findPreviousImpact(companyId, year);
    if (listNext != null && !listNext.isEmpty()) {
      impactDataDto.setNextImpactId(listNext.get(0));
    } else {
      impactDataDto.setNextImpactId(id);
    }
    if (listPrevious != null && !listPrevious.isEmpty()) {
      impactDataDto.setPreviousImpactId(listPrevious.get(0));
    } else {
      impactDataDto.setPreviousImpactId(id);
    }
    return impactDataDto;
  }


  @Override
  @Transactional
  public ResultListWrapper<ImpactDataDto> getImpactData(int pageNumber, int itemPerPage,
      String sortParam) {
    List<ImpactData> impacts = impactDataRepo
        .findBy(PageRequest.of(pageNumber - 1, itemPerPage, Sort.by(Direction.DESC, sortParam)))
        .getContent();
    List<ImpactDataDto> impactsDto = new ArrayList<>();
    for (ImpactData impact : impacts) {
      impactsDto.add(impactDataMapper.impactDataToImpactDataDto(impact));
    }
    Long count = impactDataRepo.countImpactData();
    return new ResultListWrapper<>(count, impactsDto);
  }

  @Override
  public List<ImpactAnalysisResultDto> getImpactAnalysis(FinancialAnalysis impact) {

    List<ImpactAnalysisResultDto> result = new ArrayList<>();
    List<String> companies = new ArrayList<>();
    for (String sector : impact.getFinancialSector()) {
      if (sector.equalsIgnoreCase("classic")) {
        List<ImpactClassic> classic = classicRepo.findImpactDataClassicCustom(impact.getSectors(),
            impact.getCountries(), impact.getCompanies(), impact.getFunds(), impact.getYears());
        for (ImpactClassic impactClassic : classic) {
          if (companies.contains(impactClassic.getCompany().getName())) {
            for (ImpactAnalysisResultDto impacts : result) {
              if (impacts.getCompany().getName().equals(impactClassic.getCompany().getName())) {
                impacts.getClassic()
                    .add(impactDataMapper.impactClassicToImpactClassicDto(impactClassic));
              }
            }
          } else {
            ImpactAnalysisResultDto analysis = new ImpactAnalysisResultDto();
            companies.add(impactClassic.getCompany().getName());
            analysis.setCompany(companyMapper.companyToCompanyNameDto(impactClassic.getCompany()));
            analysis.getClassic()
                .add(impactDataMapper.impactClassicToImpactClassicDto(impactClassic));
            result.add(analysis);
          }
        }
      } else if (sector.equalsIgnoreCase("banking")) {
        List<ImpactBanking> banking = bankingRepo.findImpactDataBankingCustom(impact.getSectors(),
            impact.getCountries(), impact.getCompanies(), impact.getFunds(), impact.getYears());
        for (ImpactBanking impactBanking : banking) {
          if (companies.contains(impactBanking.getCompany().getName())) {
            for (ImpactAnalysisResultDto impacts : result) {
              if (impacts.getCompany().getName().equals(impactBanking.getCompany().getName())) {
                impacts.getBanking()
                    .add(impactDataMapper.impactBankingToImpactBankingDto(impactBanking));
              }
            }
          } else {
            ImpactAnalysisResultDto analysis = new ImpactAnalysisResultDto();
            companies.add(impactBanking.getCompany().getName());
            analysis.setCompany(companyMapper.companyToCompanyNameDto(impactBanking.getCompany()));
            analysis.getBanking()
                .add(impactDataMapper.impactBankingToImpactBankingDto(impactBanking));
            result.add(analysis);
          }
        }
      } else if (sector.equalsIgnoreCase("insurance")) {
        List<ImpactInsurance> insurance = insuranceRepo.findImpactDataInsuranceCustom(
            impact.getSectors(),
            impact.getCountries(), impact.getCompanies(), impact.getFunds(), impact.getYears());
        for (ImpactInsurance impactInsurance : insurance) {
          if (companies.contains(impactInsurance.getCompany().getName())) {
            for (ImpactAnalysisResultDto impacts : result) {
              if (impacts.getCompany().getName().equals(impactInsurance.getCompany().getName())) {
                impacts.getInsurance()
                    .add(impactDataMapper.impactInsuranceToImpactInsuranceDto(impactInsurance));
              }
            }
          } else {
            ImpactAnalysisResultDto analysis = new ImpactAnalysisResultDto();
            companies.add(impactInsurance.getCompany().getName());
            analysis.setCompany(
                companyMapper.companyToCompanyNameDto(impactInsurance.getCompany()));
            analysis.getInsurance()
                .add(impactDataMapper.impactInsuranceToImpactInsuranceDto(impactInsurance));
            result.add(analysis);
          }
        }
      }
    }
    return result;

  }

}
