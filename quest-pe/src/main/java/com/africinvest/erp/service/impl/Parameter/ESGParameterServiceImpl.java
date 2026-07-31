package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.GICSMapper;
import com.africinvest.erp.converters.mappers.LocationMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.dto.esg.ESGActionPlanParametersDto;
import com.africinvest.erp.dto.esg.FicheESGParametersDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Parameter.IESGParameterService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ESGParameterServiceImpl implements IESGParameterService {


  private final DealRepository dealRepository;

  private final CompanyRepository companyRepository;

  private final IParameterService parameterService;

  private final IParameterTypesService parameterTypesService;


  private final ParameterMapper parameterMapper;

  private final IDealService dealService;

  private final LocationMapper locationMapper;

  private final GICSMapper gicsMapper;


  @Override
  @Transactional
  public ESGActionPlanParametersDto getESGActionPlanParameters() {
    ESGActionPlanParametersDto esgActionPlanParameters = new ESGActionPlanParametersDto();
    esgActionPlanParameters.setSeverityList(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.SEVERITY_ESG_AP));

    esgActionPlanParameters.setCompletionIndicatorList(parameterService.getCompletionIndicator());

    esgActionPlanParameters.setStandardPerformance(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.ESG_STANDERD_PERFORMANCE));

    esgActionPlanParameters.setCountries(parameterService.getRegions());

    esgActionPlanParameters.setActionPlanCategories(parameterService.getActionPlanCategories());

    esgActionPlanParameters.setQuarterProgressList(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.ACTION_PLAN_QUARTER_PROGRESS));

    esgActionPlanParameters.setResponsibles(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.ACTION_PLAN_RESPONSIBLE));

    return esgActionPlanParameters;
  }

  @Override
  @Transactional
  public FicheESGParametersDto getFicheParameters(Long dealId, Integer revisionId)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealService.findDealFromRepository(dealId, revisionId);
    if (deal != null) {
      if (deal.getCompany() != null) {
        Company company = deal.getCompany();
        FicheESGParametersDto ficheParameters = getFicheParametersByCompany(company);
        if (deal.getImpactThesis() != null) {
          ficheParameters.setImpactThesis(Jsoup.parse(deal.getImpactThesis()).text());
        }
        return ficheParameters;
      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }

  }

  @Override
  @Transactional
  public FicheESGParametersDto getCompanyFicheParameters(Long companyId)
      throws CompanyNotFoundException {
    if (companyId != null) {
      Company company = companyRepository.findById(companyId).orElse(null);
      return getFicheParametersByCompany(company);
    } else {
      throw new CompanyNotFoundException();
    }

  }

  @Override
  @Transactional
  public FicheESGParametersDto getESGPortalFicheParameters(Long dealId)
      throws DealNotFoundException, CompanyNotFoundException {

    FicheESGParametersDto ficheParam = new FicheESGParametersDto();
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      if (deal.getCompany() != null) {
        Company company = deal.getCompany();
        if (deal.getCompany().getName() != null) {
          ficheParam.setCompanyName(deal.getCompany().getName());
        }
        if (deal.getCompany().getEAndgCategory() != null) {
          ficheParam.setEnvironmentalCategory(
              parameterMapper.parameterToParameterDto(deal.getCompany().getEAndgCategory()));
        }
        if (deal.getCompany() != null && deal.getCompany().getFullAddress() != null
            && deal.getCompany().getFullAddress().getCountry() != null) {
          ficheParam.setCountry(
              locationMapper.locationToLocationDto(deal.getCompany().getFullAddress().getCountry()));
        }
        if (deal.getCompany().getBusinessDescription() != null) {
          ficheParam.setDescription(deal.getCompany().getBusinessDescription());
        }
        Double invAmount = 0d;
        for (Deal dl : company.getDeals()) {
          if (dl.getFirstInvestment() != null
              && dl.getFirstInvestment().getInvestmentSize() != null) {
            invAmount += dl.getFirstInvestment().getInvestmentSize();
          }
          for (InvestmentEntity coInvestment : dl.getCoInvestments()) {
            if (coInvestment.getInvestmentSize() != null) {
              invAmount += coInvestment.getInvestmentSize();
            }
          }
        }
        ficheParam.setInvestmentAmount(invAmount);
      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }

    return ficheParam;

  }


  public FicheESGParametersDto getFicheParametersByCompany(Company company) {
    FicheESGParametersDto ficheParam = new FicheESGParametersDto();
    if (company.getName() != null) {
      ficheParam.setCompanyName(company.getName());
    }
    if (company.getEAndgCategory() != null) {
      ficheParam.setEnvironmentalCategory(
          parameterMapper.parameterToParameterDto(company.getEAndgCategory()));
    }
    if (company.getFullAddress() != null) {
      if (company.getFullAddress().getCountry() != null) {
        ficheParam.setCountry(
            locationMapper.locationToLocationDto(company.getFullAddress().getCountry()));
      }
    }
    if (company.getBusinessDescription() != null) {
      ficheParam.setDescription(Jsoup.parse(company.getBusinessDescription()).text());
    }
    List<GICSDto> industrySectors = new ArrayList<>();
    if (company.getSectors() != null) {
      for (GICS gics : company.getSectors()) {
        industrySectors.add(gicsMapper.gicsToGICSDto(gics));
      }
      ficheParam.setIndustrySectors(industrySectors);
    }

    Double invAmount = 0d;
    for (Deal dl : company.getDeals()) {
      if (dl.getFirstInvestment() != null && dl.getFirstInvestment().getInvestmentSize() != null) {
        invAmount += dl.getFirstInvestment().getInvestmentSize();
      }
      for (InvestmentEntity coInvestment : dl.getCoInvestments()) {
        if (coInvestment.getInvestmentSize() != null) {
          invAmount += coInvestment.getInvestmentSize();
        }
      }
    }

    ficheParam.setActionPlanStatus(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.ACTION_PLAN_STATUS));

    ficheParam.setInvestmentAmount(invAmount);

    ficheParam.setSector(
        company.getCompanySector().stream().map(gicsMapper::gicsToGICSDto)
            .collect(Collectors.toList()));

    ficheParam.setGroupIndustry(company.getCompanyGroupIndustry().stream()
        .map(gicsMapper::gicsToGICSDto).collect(Collectors.toList()));

    ficheParam.setSiteCategories(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.ESG_SITE_CATEGORY));

    return ficheParam;
  }

}
