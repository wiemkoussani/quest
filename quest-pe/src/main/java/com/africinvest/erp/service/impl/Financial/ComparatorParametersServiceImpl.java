package com.africinvest.erp.service.impl.Financial;

import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deliverable.ComparatorChartPoint;
import com.africinvest.erp.domain.deliverable.ComparatorParameters;
import com.africinvest.erp.domain.financial.FinancialComparisonBloc;
import com.africinvest.erp.domain.financial.FinancialComparisonParameters;
import com.africinvest.erp.domain.financial.PortalComparatorBloc;
import com.africinvest.erp.domain.financial.PortalComparatorConfiguration;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.comparator.ComparatorParametersDto;
import com.africinvest.erp.dto.comparator.PortalComparatorConfigurationNameDto;
import com.africinvest.erp.dto.comparator.PortalComparatorParameterDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.financial.FinancialPortfilioParameters;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.ResultNotFoundException;
import com.africinvest.erp.repository.deliverable.ComparatorChartPointRepository;
import com.africinvest.erp.repository.deliverable.ComparatorParametersRepository;
import com.africinvest.erp.repository.financial.FinancialComparisonBlocRepository;
import com.africinvest.erp.repository.financial.FinancialComparisonParametersRepository;
import com.africinvest.erp.repository.financial.PortalComparatorBlocRepository;
import com.africinvest.erp.repository.financial.PortalComparatorConfigurationRepository;
import com.africinvest.erp.service.Financial.IComparatorParametersService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ComparatorParametersServiceImpl implements IComparatorParametersService {

  private final IParameterTypesService parameterTypesService;
  private final ComparatorParametersRepository comparatorParametersRepository;
  private final FinancialComparisonBlocRepository financialComparisonBlocRepository;
  private final FinancialComparisonParametersRepository financialComparisonParametersRepository;
  private final LocationMapper locationMapper;
  private final GICSMapper gicsMapper;
  private final ParameterMapper parameterMapper;
  private final PortalComparatorConfigurationRepository portalComparatorConfigurationRepository;
  private final PortalComparatorBlocRepository portalComparatorBlocRepository;
  private final ComparatorChartPointRepository comparatorChartPointRepository;
  private final SessionBean sessionBean;
  private final IParameterService parameterService;
  private final InvestorPortalSession investorSessionBean;
  private final IPortfolioService portfolioService;
  private final CompanyMapper companyMapper;
  private final FinancialMapper financialMapper;

  @Override
  public ComparatorParametersDto saveComparatorParameters(
      ComparatorParametersDto financialComparatorParameters) {

    ComparatorParameters comparatorParameters = financialMapper.comparatorParametersDtoToComparatorParameters(
        financialComparatorParameters);
    ComparatorParameters comparatorDom = comparatorParametersRepository.save(comparatorParameters);

    Iterator<CompanyNameDto> companyIterator = financialComparatorParameters.getCompanies()
        .iterator();
    Company currentCompany;
    comparatorDom.getCompanies().clear();
    while (companyIterator.hasNext()) {
      currentCompany = companyMapper.companyNameDtoToCompany(companyIterator.next());
      comparatorDom.getCompanies().add(currentCompany);
    }

    Iterator<LocationDto> countryIterator = financialComparatorParameters.getCountries().iterator();
    Location currentCountry;
    comparatorDom.getCountries().clear();
    while (countryIterator.hasNext()) {
      currentCountry = locationMapper.locationDtoToLocation(countryIterator.next());
      comparatorDom.getCountries().add(currentCountry);
    }

    Iterator<GICSDto> gicsIterator = financialComparatorParameters.getSectorsGICS().iterator();
    GICS currentSector;
    comparatorDom.getSectorsGICS().clear();
    while (gicsIterator.hasNext()) {
      currentSector = gicsMapper.gicsDtoToGICS(gicsIterator.next());
      comparatorDom.getSectorsGICS().add(currentSector);
    }

    Iterator<ParameterDto> financialSectorIterator = financialComparatorParameters.getFinancialSectors()
        .iterator();
    Parameter currentFinancialSector;
    comparatorDom.getFinancialSectors().clear();
    while (financialSectorIterator.hasNext()) {
      currentFinancialSector = parameterMapper.parameterDtoToParameter(
          financialSectorIterator.next());
      comparatorDom.getFinancialSectors().add(currentFinancialSector);
    }

    Iterator<FinancialComparisonParameters> comparaison = financialComparatorParameters
        .getFinancialComparisonParameters().iterator();
    FinancialComparisonParameters currentComparaison;
    comparatorDom.getFinancialComparisonParameters().clear();
    while (comparaison.hasNext()) {
      currentComparaison = comparaison.next();
      FinancialComparisonBloc firstBlocDom = financialComparisonBlocRepository
          .save(currentComparaison.getFirstBloc());
      FinancialComparisonBloc secondBlocDom = financialComparisonBlocRepository
          .save(currentComparaison.getSecondBloc());
      currentComparaison.setFirstBloc(firstBlocDom);
      currentComparaison.setSecondBloc(secondBlocDom);
      currentComparaison = financialComparisonParametersRepository.save(currentComparaison);
      comparatorDom.getFinancialComparisonParameters().add(currentComparaison);
    }
    comparatorDom = comparatorParametersRepository.save(comparatorDom);
    return financialMapper.comparatorParametersToComparatorParametersDto(
        comparatorDom);

  }

  @Override
  @Transactional
  public ComparatorParametersDto findComparatorParametersById(Long id)
      throws ResultNotFoundException {
    if (id != null) {
      ComparatorParameters comparatorParameters = comparatorParametersRepository.findById(id)
          .orElse(null);
      return financialMapper.comparatorParametersToComparatorParametersDto(comparatorParameters);
    }
    throw new ResultNotFoundException();
  }

  @Override
  @Transactional
  public ResultListWrapper<ComparatorParametersDto> findAllComparatorParameters(int pageNumber,
      int itemPerPage) {
    List<ComparatorParameters> dom = comparatorParametersRepository
        .findAll(PageRequest.of(pageNumber - 1, itemPerPage)).getContent();
    List<ComparatorParametersDto> dto = new ArrayList<>();
    for (ComparatorParameters comparator : dom) {
      dto.add(financialMapper.comparatorParametersToComparatorParametersDto(comparator));
    }
    return new ResultListWrapper<>(comparatorParametersRepository.count(), dto);
  }

  @Override
  public PortalComparatorParameterDto saveComparatorParameters(
      PortalComparatorParameterDto comparatorConfiguration) {
    PortalComparatorConfiguration comparatorParameters = financialMapper.portalComparatorParameterDtoToPortalComparatorConfiguration(
        comparatorConfiguration);
    return savePortalComparatorParameter(comparatorConfiguration, comparatorParameters);
  }

  public PortalComparatorParameterDto savePortalComparatorParameter(PortalComparatorParameterDto comparatorConfiguration,
      PortalComparatorConfiguration comparatorParameters) {
    PortalComparatorConfiguration comparatorDom = portalComparatorConfigurationRepository
        .save(comparatorParameters);

    Iterator<CompanyNameDto> companyIterator = comparatorConfiguration.getCompanies().iterator();
    Company currentCompany;
    comparatorDom.getCompanies().clear();
    while (companyIterator.hasNext()) {
      currentCompany = companyMapper.companyNameDtoToCompany(companyIterator.next());
      comparatorDom.getCompanies().add(currentCompany);
    }

    Iterator<CompanyNameDto> filteredCompanyIterator = comparatorConfiguration.getFilteredCompanies()
        .iterator();
    Company filteredCompany;
    comparatorDom.getFilteredCompanies().clear();
    while (filteredCompanyIterator.hasNext()) {
      filteredCompany = companyMapper.companyNameDtoToCompany(filteredCompanyIterator.next());
      comparatorDom.getFilteredCompanies().add(filteredCompany);
    }

    Iterator<Long> countryIterator = comparatorConfiguration.getCountries().iterator();
    comparatorDom.getCountries().clear();
    while (countryIterator.hasNext()) {
      Location currentCountry = new Location();
      currentCountry.setId(countryIterator.next());
      comparatorDom.getCountries().add(currentCountry);
    }

    Iterator<Long> gicsIterator = comparatorConfiguration.getSectorsGICS().iterator();
    comparatorDom.getSectorsGICS().clear();
    while (gicsIterator.hasNext()) {
      GICS currentSector = new GICS();
      currentSector.setId(gicsIterator.next());
      comparatorDom.getSectorsGICS().add(currentSector);
    }

    Iterator<ParameterDto> financialSectorIterator = comparatorConfiguration.getFinancialSectors()
        .iterator();
    Parameter currentFinancialSector;
    comparatorDom.getFinancialSectors().clear();
    while (financialSectorIterator.hasNext()) {
      currentFinancialSector = parameterMapper.parameterDtoToParameter(
          financialSectorIterator.next());
      comparatorDom.getFinancialSectors().add(currentFinancialSector);
    }

    Iterator<AfricinvestEntityDto> fundsIterator = comparatorConfiguration.getFunds().iterator();
    comparatorDom.getFunds().clear();
    while (fundsIterator.hasNext()) {
      Fund currentFund = new Fund();
      currentFund.setId(fundsIterator.next().getId());
      comparatorDom.getFunds().add(currentFund);
    }

    comparatorDom.getChartPoints().clear();
    if (!comparatorConfiguration.getXValues().isEmpty()) {
      for (int i = 0; i < comparatorConfiguration.getXValues().size(); i++) {
        ComparatorChartPoint point = new ComparatorChartPoint();
        point.setX(comparatorConfiguration.getXValues().get(i));
        point.setY(comparatorConfiguration.getYValues().get(i));
        point = comparatorChartPointRepository.save(point);
        comparatorDom.getChartPoints().add(point);
      }
    }

    setPortalComparatorBlocs(comparatorConfiguration, comparatorDom);
    comparatorDom = portalComparatorConfigurationRepository.save(comparatorDom);
    return financialMapper.portalComparatorConfigurationToPortalComparatorParameterDto(
        comparatorDom);
  }

  public void setPortalComparatorBlocs(PortalComparatorParameterDto comparatorConfiguration, PortalComparatorConfiguration comparatorDom) {
    Iterator<PortalComparatorBloc> comparaison = comparatorConfiguration.getFinancialComparisonParameters()
        .iterator();
    PortalComparatorBloc currentbloc;
    comparatorDom.getBlocs().clear();
    while (comparaison.hasNext()) {
      currentbloc = comparaison.next();
      if (currentbloc.getIndicatorBloc() != null) {
        FinancialComparisonBloc indicatorBloc = financialComparisonBlocRepository
            .save(currentbloc.getIndicatorBloc());
        currentbloc.setIndicatorBloc(indicatorBloc);
        currentbloc.setOperationBloc(null);
        currentbloc = portalComparatorBlocRepository.save(currentbloc);
        comparatorDom.getBlocs().add(currentbloc);
      } else {
        FinancialComparisonBloc firstBlocDom = financialComparisonBlocRepository
            .save(currentbloc.getOperationBloc().getFirstBloc());
        FinancialComparisonBloc secondBlocDom = financialComparisonBlocRepository
            .save(currentbloc.getOperationBloc().getSecondBloc());
        FinancialComparisonParameters operationbloc = new FinancialComparisonParameters();
        operationbloc.setFirstBloc(firstBlocDom);
        operationbloc.setSecondBloc(secondBlocDom);
        operationbloc.setOperation(currentbloc.getOperationBloc().getOperation());
        operationbloc = financialComparisonParametersRepository.save(operationbloc);
        currentbloc.setOperationBloc(operationbloc);
        currentbloc = portalComparatorBlocRepository.save(currentbloc);
        comparatorDom.getBlocs().add(currentbloc);
      }
    }
  }

  @Override
  public List<PortalComparatorConfigurationNameDto> getAllFinancialConfigs() {
    List<PortalComparatorConfiguration> configs = portalComparatorConfigurationRepository
        .getAllFinancialConfigurations();
    List<PortalComparatorConfigurationNameDto> configsDto = new ArrayList<>();
    for (PortalComparatorConfiguration conf : configs) {
      configsDto.add(
          financialMapper.portalComparatorConfigurationToPortalComparatorConfigurationNameDto(
              conf));
    }
    return configsDto;
  }

  @Override
  public List<PortalComparatorConfigurationNameDto> getAllImpactDataConfigs() {
    List<PortalComparatorConfiguration> configs = portalComparatorConfigurationRepository
        .getAllImpactDataConfigurations();
    List<PortalComparatorConfigurationNameDto> configsDto = new ArrayList<>();
    for (PortalComparatorConfiguration conf : configs) {
      configsDto.add(
          financialMapper.portalComparatorConfigurationToPortalComparatorConfigurationNameDto(
              conf));
    }
    return configsDto;
  }

  @Override
  @Transactional
  public PortalComparatorParameterDto findComparatorConfigurationById(Long configId) {
    PortalComparatorConfiguration config = portalComparatorConfigurationRepository.findById(
        configId).orElse(null);
    return financialMapper.portalComparatorConfigurationToPortalComparatorParameterDto(
        config);
  }

  @Override
  @Transactional
  public FinancialPortfilioParameters getFinancialComparatorParameters() {
    FinancialPortfilioParameters param = new FinancialPortfilioParameters();
    Long investorId = sessionBean.getUser().getInvestor().getId();
    List<Deal> deals = portfolioService.findAllPortfoliosByInvestor(investorId);
    for (Deal deal : deals) {
      param.getCompanies().add(companyMapper.companyToCompanyNameDto(deal.getCompany()));
    }
    param.setCountries(parameterService.getRegions());
    param.setSectors(parameterService.getSectors());
    param.setFinancialSector(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.FINANCIAL_SECTOR));
    param.setFinancialType(parameterService.getFinancialType());
    return param;
  }

  @Override
  @Transactional
  public FinancialPortfilioParameters getPortalFinancialComparatorParameters() {
    FinancialPortfilioParameters param = new FinancialPortfilioParameters();
    Long investorId = investorSessionBean.getActiveInvestor().getId();
    List<Deal> deals = portfolioService.findAllPortfoliosByInvestor(investorId);
    for (Deal deal : deals) {
      param.getCompanies().add(companyMapper.companyToCompanyNameDto(deal.getCompany()));
    }
    param.setCountries(parameterService.getRegions());
    param.setSectors(parameterService.getSectors());
    param.setFinancialSector(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.FINANCIAL_SECTOR));
    param.setFinancialType(parameterService.getFinancialType());
    return param;
  }

  @Override
  public PortalComparatorParameterDto savePortalComparatorParameters(
      PortalComparatorParameterDto comparatorConfiguration) {
    PortalComparatorConfiguration comparatorParameters = financialMapper.portalComparatorParameterDtoToPortalComparatorConfiguration(
        comparatorConfiguration);
    InvestorPortalUser investorPortalUser = investorSessionBean.getUser();
    comparatorParameters.setInvestorPortalUser(investorPortalUser);
    return savePortalComparatorParameter(comparatorConfiguration, comparatorParameters);
  }

  @Override
  public List<PortalComparatorConfigurationNameDto> getAllPortalFinancialConfigs() {
    List<PortalComparatorConfiguration> configs = portalComparatorConfigurationRepository
        .getAllPortalFinancialConfigurations(investorSessionBean.getUser());
    List<PortalComparatorConfigurationNameDto> configsDto = new ArrayList<>();
    for (PortalComparatorConfiguration conf : configs) {
      configsDto.add(
          financialMapper.portalComparatorConfigurationToPortalComparatorConfigurationNameDto(
              conf));
    }
    return configsDto;
  }

  @Override
  public List<PortalComparatorConfigurationNameDto> getAllPortalImpactDataConfigs() {
    List<PortalComparatorConfiguration> configs = portalComparatorConfigurationRepository
        .getAllPortalImpactDataConfigurations(investorSessionBean.getUser());
    List<PortalComparatorConfigurationNameDto> configsDto = new ArrayList<>();
    for (PortalComparatorConfiguration conf : configs) {
      configsDto.add(
          financialMapper.portalComparatorConfigurationToPortalComparatorConfigurationNameDto(
              conf));
    }
    return configsDto;
  }

}
