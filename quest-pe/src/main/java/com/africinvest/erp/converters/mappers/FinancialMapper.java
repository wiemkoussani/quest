package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.ExitTerm;
import com.africinvest.erp.domain.deliverable.ComparatorChartPoint;
import com.africinvest.erp.domain.deliverable.ComparatorParameters;
import com.africinvest.erp.domain.financial.*;
import com.africinvest.erp.domain.impactData.ImpactBanking;
import com.africinvest.erp.domain.impactData.ImpactClassic;
import com.africinvest.erp.domain.impactData.ImpactData;
import com.africinvest.erp.domain.impactData.ImpactInsurance;
import com.africinvest.erp.dto.comparator.ComparatorParametersDto;
import com.africinvest.erp.dto.comparator.PortalComparatorConfigurationNameDto;
import com.africinvest.erp.dto.comparator.PortalComparatorParameterDto;
import com.africinvest.erp.dto.deal.ExitTermDto;
import com.africinvest.erp.dto.financial.*;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.repository.deal.ExitTermRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class, CompanyMapper.class,
    LocationMapper.class, GICSMapper.class,
    ExitMapper.class, AfricinvestEntityMapper.class,
    DealCompanyParametersMapper.class, DocumentMapper.class,
    CurrencyMapper.class})

public abstract class FinancialMapper {

  @Autowired
  private ExitTermRepository exitTermRepository;
  @Autowired
  private ExitMapper exitMapper;


  public abstract FinancialDto financialToFinancialDto(Financial financial);


  @Mapping(target = "documents", ignore = true)
  public abstract Financial financialDtoToFinancial(FinancialDto financialDto);


  public abstract FinancialClassicDto financialClassicToFinancialClassicDto(
      FinancialClassic financial);


  @Mapping(target = "documents", ignore = true)
  public abstract FinancialClassic financialClassicDtoToFinancialClassic(
      FinancialClassicDto financialDto);


  public abstract FinancialBankingDto financialBankingToFinancialBankingDto(
      FinancialBanking financial);


  @Mapping(target = "documents", ignore = true)
  public abstract FinancialBanking financialBankingDtoToFinancialBanking(
      FinancialBankingDto financialDto);


  @Mapping(target = "underWritingLiabilitiesCoverage", source = "underwritingLiabilitiesCoverage")
  public abstract FinancialInsuranceDto financialInsuranceToFinancialInsuranceDto(
      FinancialInsurance financial);


  @Mapping(target = "underwritingLiabilitiesCoverage", source = "underWritingLiabilitiesCoverage")
  @Mapping(target = "documents", ignore = true)
  public abstract FinancialInsurance financialInsuranceDtoToFinancialInsurance(
      FinancialInsuranceDto financialDto);


  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "id", source = "id")
  @Mapping(target = "name", source = "name")
  public abstract ComparatorParameters comparatorParametersDtoToComparatorParameters(
      ComparatorParametersDto dto);


  public abstract ComparatorParametersDto comparatorParametersToComparatorParametersDto(
      ComparatorParameters comparator);


  public FinancialPortalDto dealToFinancialPortalDto(Deal deal) {
    FinancialPortalDto financialDto = new FinancialPortalDto();
    FinancialOverviewDto financialEntry = new FinancialOverviewDto();
    FinancialOverviewDto financialExit = new FinancialOverviewDto();
    financialEntry.setSales(deal.getSales());
    financialEntry.setEbitda(deal.getCompany().getEbitda());
    financialEntry.setNetDebt(deal.getCompany().getNetDebt());
    financialEntry.setNetEquity(deal.getCompany().getNetEquity());
    financialEntry.setNumberOfEmployees(
        deal.getCompany().getNumberOfEmployees() == null ? 0 : Math.toIntExact(deal.getCompany().getNumberOfEmployees()));
    financialEntry.setTotalAssets(deal.getCompany().getTotalAssets());
    financialDto.setFinancialsasAtEntry(financialEntry);
    financialDto.setPriceEarning(deal.getPriceEarning());
    financialDto.setPriceToBook(deal.getPriceToBook());
    if (deal.getProcess() != null && deal.getProcess().getCurrentStatus().getName().equals(DealStatusEnum.IN_PORTFOLIO)) {
      if (deal.getCompany().getFinancials() != null) {
        setInPortfolioFinancialExit(deal, financialExit);
      }
    } else if (deal.getProcess() != null && deal.getProcess().getCurrentStatus().getName().equals(DealStatusEnum.EXITED)) {
      setExitedFinancialExit(deal, financialExit);
    }
    financialDto.setFinancialsasOfDateExit(financialExit);
    return financialDto;
  }

  public void setExitedFinancialExit(Deal deal, FinancialOverviewDto financialExit) {
    ExitTerm exitDom = exitTermRepository.findByDealId(deal.getId());
    ExitTermDto exitDto = exitMapper.exitTermToExitTermDto(exitDom);
    financialExit.setSales(exitDto.getSales());
    financialExit.setNetDebt(exitDto.getNetDebt());
    financialExit.setNetEquity(exitDto.getNetEquity());
    financialExit.setNumberOfEmployees(exitDto.getNumberOfEmployees().intValue());
    financialExit.setTotalAssets(exitDto.getTotalAssets());
    financialExit.setEbitda(exitDto.getMultipleEbitda());
  }

  public void setInPortfolioFinancialExit(Deal deal, FinancialOverviewDto financialExit) {
    Financial lastFinancial = new Financial();
    lastFinancial.setYear(0);
    for (Financial financial : deal.getCompany().getFinancials()) {
      if (financial.getFinancialType().getValue().equalsIgnoreCase("Annual")
          && financial.getYear() >= lastFinancial.getYear()
          && deal.getCompany().getFinancialESGSector().getValue()
          .equalsIgnoreCase(financial.getFinancialSector().getValue())) {
        lastFinancial = financial;
      }
    }
    if (lastFinancial.getId() != null) {
      if (lastFinancial.getFinancialSector().getValue().equalsIgnoreCase("Classic")) {
        FinancialClassic classicFinancial = (FinancialClassic) lastFinancial;
        financialExit.setSales(classicFinancial.getRevenues());
        financialExit.setEbitda(classicFinancial.getEbitda());
        financialExit.setNetEquity(classicFinancial.getTotalShareholdersFunds());
        financialExit.setNetDebt(classicFinancial.getNetDebt());
        financialExit.setTotalAssets(classicFinancial.getTotalAssets());
        if (deal.getCompany().getImpacts() != null) {
          ImpactData impact = new ImpactClassic();
          impact.setYear(0);
          for (ImpactData companyImpact : deal.getCompany().getImpacts()) {
            if (companyImpact.getFinancialSector().getValue()
                .equalsIgnoreCase(deal.getCompany().getFinancialESGSector().getValue())
                && companyImpact.getYear() >= impact.getYear()) {
              impact = companyImpact;
            }
          }
          ImpactClassic classicImpact = (ImpactClassic) impact;
          financialExit.setNumberOfEmployees(classicImpact.getNumberOfDirectJobs());
        }
      }
      if (lastFinancial.getFinancialSector().getValue().equalsIgnoreCase("Banking")) {
        FinancialBanking bankingFinancial = (FinancialBanking) lastFinancial;
        financialExit.setSales(bankingFinancial.getNetBankingIncome());
        financialExit.setEbitda(bankingFinancial.getProfitAfterTaxes());
        financialExit.setNetEquity(bankingFinancial.getNetEquity());
        financialExit.setTotalAssets(bankingFinancial.getTotalAssets());
        if (deal.getCompany().getImpacts() != null) {
          ImpactData impact = new ImpactBanking();
          impact.setYear(0);
          for (ImpactData companyImpact : deal.getCompany().getImpacts()) {
            if (companyImpact.getFinancialSector().getValue()
                .equalsIgnoreCase(deal.getCompany().getFinancialESGSector().getValue())
                && companyImpact.getYear() >= impact.getYear()) {
              impact = companyImpact;
            }
          }
          ImpactBanking bankingImpact = (ImpactBanking) impact;
          financialExit.setNumberOfEmployees(bankingImpact.getNumberOfFullTimeEmployees());
        }
      }
      if (lastFinancial.getFinancialSector().getValue().equalsIgnoreCase("Insurance")) {
        FinancialInsurance insuranceFinancial = (FinancialInsurance) lastFinancial;
        financialExit.setSales(insuranceFinancial.getGrossPremiums());
        financialExit.setEbitda(insuranceFinancial.getNetTechnicalMargin());
        financialExit.setNetEquity(insuranceFinancial.getEquity());
        if (deal.getCompany().getImpacts() != null) {
          ImpactData impact = new ImpactInsurance();
          impact.setYear(0);
          for (ImpactData companyImpact : deal.getCompany().getImpacts()) {
            if (companyImpact.getFinancialSector().getValue()
                .equalsIgnoreCase(deal.getCompany().getFinancialESGSector().getValue())
                && companyImpact.getYear() >= impact.getYear()) {
              impact = companyImpact;
            }
          }
          ImpactInsurance insuranceImpact = (ImpactInsurance) impact;
          financialExit.setNumberOfEmployees(insuranceImpact.getNumberOfFullTimeEmployees());
        }
      }
    }
  }


  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "id", source = "id")
  @Mapping(target = "name", source = "name")
  @Mapping(target = "type", source = "type")
  @Mapping(target = "XTitle", source = "XTitle")
  @Mapping(target = "YTitle", source = "YTitle")
  public abstract PortalComparatorConfiguration portalComparatorParameterDtoToPortalComparatorConfiguration(
      PortalComparatorParameterDto dto);


  public abstract PortalComparatorConfigurationNameDto portalComparatorConfigurationToPortalComparatorConfigurationNameDto(
      PortalComparatorConfiguration config);


  @Mapping(target = "countries", source = "config", qualifiedByName = "getCountries")
  @Mapping(target = "sectorsGICS", source = "config", qualifiedByName = "getSectorsGICS")
  @Mapping(target = "financialComparisonParameters", source = "blocs")
  @Mapping(target = "XValues", source = "config", qualifiedByName = "getXValues")
  @Mapping(target = "YValues", source = "config", qualifiedByName = "getYValues")
  public abstract PortalComparatorParameterDto portalComparatorConfigurationToPortalComparatorParameterDto(
      PortalComparatorConfiguration config);

  @Named("getCountries")
  protected List<Long> getCountries(PortalComparatorConfiguration config) {
    if (config.getCountries() == null) {
      return new ArrayList<>();
    }
    return config.getCountries().stream()
        .map(Location::getId).collect(Collectors.toList());
  }

  @Named("getSectorsGICS")
  protected List<Long> getSectorsGICS(PortalComparatorConfiguration config) {
    if (config.getSectorsGICS() == null) {
      return new ArrayList<>();
    }
    return config.getSectorsGICS().stream()
        .map(GICS::getId).collect(Collectors.toList());
  }

  @Named("getXValues")
  protected List<Double> getXValues(PortalComparatorConfiguration config) {
    if (config.getChartPoints() == null) {
      return new ArrayList<>();
    }
    return config.getChartPoints().stream()
        .map(ComparatorChartPoint::getX).collect(Collectors.toList());
  }

  @Named("getYValues")
  protected List<Double> getYValues(PortalComparatorConfiguration config) {
    if (config.getChartPoints() == null) {
      return new ArrayList<>();
    }
    return config.getChartPoints().stream()
        .map(ComparatorChartPoint::getY).collect(Collectors.toList());
  }


}
