package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.GICSMapper;
import com.africinvest.erp.converters.mappers.LocationMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.commons.GICSParticipation;
import com.africinvest.erp.domain.commons.LocationParticipation;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.dto.cashflow.OperationTypeCashflowsDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.reporting.*;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.exception.WorkflowDefinitionNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.service.Deal.IDealFilterService;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.Parameter.IReportingDistributionService;
import com.africinvest.erp.service.Reporting.ReportingMapInitService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.utils.formatters.NumericFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ReportingDistributionServiceImpl implements IReportingDistributionService {

  private final ReportingMapInitService reportingMapInitService;

  private final ParameterMapper parameterMapper;

  private final IForexService forexService;

  private final IWorkflowService workflowDefinitionService;

  private final DealRepository dealRepository;

  private final IDealFilterService dealFilterService;
  private final GICSMapper gICSMapper;
  private final LocationMapper locationMapper;
  private List<DealTypeEnum> treatedDealStatus = new ArrayList<>() {
    {
      add(DealTypeEnum.COINV);
      add(DealTypeEnum.CROSSINV);
      add(DealTypeEnum.INITIALINV);
    }
  };

  @Override
  @Transactional
  public List<ReportingDistributionDto> getOperationTypeStats(ReportingFilterDto filter) {
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    HashMap<ParameterDto, List<FundCashflow>> cashflowsByOperationTypeMap = new HashMap<>();
    cashflowsByOperationTypeMap.clear();
    List<OperationTypeCashflowsDto> OTCashflows = new ArrayList<>();
    for (Deal deal : deals) {
      if (deal.getOperationType() != null && deal.getOperationType().isActive()) {
        Set<FundCashflow> cashflowsByDeal;
        cashflowsByDeal = reportingMapInitService.getFundCashflowsMap().get(deal.getId());
        if (cashflowsByDeal != null) {
          ParameterDto operationType = parameterMapper.parameterToParameterDto(
              deal.getOperationType());
          OperationTypeCashflowsDto otCashflowDto = new OperationTypeCashflowsDto(operationType);
          if (OTCashflows.contains(otCashflowDto)) {
            Integer index = OTCashflows.indexOf(otCashflowDto);
            List<FundCashflow> cashflows = OTCashflows.get(index).getFundCashflows();
            cashflows.addAll(cashflowsByDeal);
          } else {
            otCashflowDto.getFundCashflows().addAll(cashflowsByDeal);
            OTCashflows.add(otCashflowDto);
          }
        }
      }

    }
    return calculateStatPerOperationType(OTCashflows);
  }

  @Override
  @Transactional
  public List<ReportingDistributionDto> calculateStatPerOperationType(
      List<OperationTypeCashflowsDto> cashflowsByOperationType) {
    List<ReportingDistributionDto> operationTypeStats = new ArrayList<>();
    HashMap<ParameterDto, ReportingDistributionDto> operationTypeStatsMap = new HashMap<>();
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");
    Fund fund;
    double euroRateCoeff;
    Double investedAmountInEur;
    Double totalInvestedAmountInEur = 0d;
    Currency currency;
    for (OperationTypeCashflowsDto cashflowDto : cashflowsByOperationType) {
      if (cashflowDto.getFundCashflows() != null) {
        for (FundCashflow cf : cashflowDto.getFundCashflows()) {
          fund = cf.getFund();
          currency = fund.getCurrency();
          euroRateCoeff = euroRate / lastFxRates.get(currency.getName());
          investedAmountInEur = cf.getAmountInFcy() * euroRateCoeff;
          totalInvestedAmountInEur += investedAmountInEur;
          if (operationTypeStatsMap.get(cashflowDto.getOperationType()) != null) {
            ReportingDistributionDto statsDto = operationTypeStatsMap.get(
                cashflowDto.getOperationType());
            statsDto.setAmount(
                NumericFormatter.formatAmount(statsDto.getAmount() + investedAmountInEur));
            operationTypeStatsMap.put(cashflowDto.getOperationType(), statsDto);
          } else {
            ReportingDistributionDto statsDto = new ReportingDistributionDto(
                cashflowDto.getOperationType().getValue(), investedAmountInEur);
            operationTypeStatsMap.put(cashflowDto.getOperationType(), statsDto);
          }
        }
      }
    }
    for (Map.Entry<ParameterDto, ReportingDistributionDto> operationEntry : operationTypeStatsMap.entrySet()) {
      ReportingDistributionDto statDto = operationEntry.getValue();
      statDto.setPercentage((float) (statDto.getAmount() / totalInvestedAmountInEur));
      operationTypeStats.add(statDto);
    }
    return operationTypeStats;
  }

  @Override
  @Transactional
  public List<ReportingCompaniesDistributionDto> getCompaniesDistributionBySector(
      ReportingFilterDto filter) {
    List<ReportingCompaniesDistributionDto> companiesDistributionPerSectorStats = new ArrayList<>();
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    HashMap<GICSDto, ReportingCompaniesDistributionDto> companiesByAllSectorsMap = new HashMap<>();
    HashMap<GICSDto, ReportingCompaniesDistributionDto> companiesByIndustryMap;
    HashMap<GICSDto, ReportingCompaniesDistributionDto> companiesByGroupIndustryMap;
    HashMap<GICSDto, ReportingCompaniesDistributionDto> companiesBySectorMap;
    HashMap<GICSDto, List<Long>> countedCompaniesBySectorMap = new HashMap<>();
    Company company = null;
    for (Deal deal : deals) {
      company = deal.getCompany();
      if (company.getDynamicCompanyStatus().equals(CompanyDynamicStatusEnum.IN_PORTFOLIO)
          || company.getDynamicCompanyStatus().equals(CompanyDynamicStatusEnum.EXITED)) {
        for (GICSParticipation participation : company.getSectorsParticipation()) {
          GICSDto gicsDto = gICSMapper.gicsToGICSDto(participation.getSector());
          ReportingCompaniesDistributionDto companyPerSector = new ReportingCompaniesDistributionDto(
              gicsDto.getName(), company);
          if (companiesByAllSectorsMap.get(gicsDto) == null) {
            companiesByAllSectorsMap.put(gicsDto, companyPerSector);
            List<Long> companyIds = new ArrayList<>();
            companyIds.add(company.getId());
            countedCompaniesBySectorMap.put(gicsDto, companyIds);
          } else {
            if (!countedCompaniesBySectorMap.get(gicsDto).contains(company.getId())) {
              companiesByAllSectorsMap.get(gicsDto).addToNbOfCompanies(companyPerSector);
              countedCompaniesBySectorMap.get(gicsDto).add(company.getId());
            }
          }
        }
      }
    }
    if (!companiesByAllSectorsMap.isEmpty()) {
      companiesByIndustryMap = buildNextLevelOfCompaniesPerSectorTree(companiesByAllSectorsMap);
      companiesByGroupIndustryMap = buildNextLevelOfCompaniesPerSectorTree(companiesByIndustryMap);
      companiesBySectorMap = buildNextLevelOfCompaniesPerSectorTree(companiesByGroupIndustryMap);
      for (Map.Entry<GICSDto, ReportingCompaniesDistributionDto> entry : companiesBySectorMap.entrySet()) {
        companiesDistributionPerSectorStats.add(entry.getValue());
      }
    }
    return companiesDistributionPerSectorStats;
  }

  @Transactional
  public HashMap<GICSDto, ReportingCompaniesDistributionDto> buildNextLevelOfCompaniesPerSectorTree(
      HashMap<GICSDto, ReportingCompaniesDistributionDto> companiesBySectorMap) {
    HashMap<GICSDto, ReportingCompaniesDistributionDto> nextLevelOfCompanyPerSector = new HashMap<>();
    ReportingCompaniesDistributionDto parentCompanyDistributionPerSector;
    GICSDto gicsDto;
    ReportingCompaniesDistributionDto companyDistributionPerSector;
    for (Map.Entry<GICSDto, ReportingCompaniesDistributionDto> entry : companiesBySectorMap.entrySet()) {
      gicsDto = entry.getKey();
      companyDistributionPerSector = entry.getValue();
      parentCompanyDistributionPerSector = nextLevelOfCompanyPerSector.get(gicsDto.getParent());
      if (Objects.nonNull(gicsDto.getParent()) &&
          Objects.nonNull(gicsDto.getParent().getName())) {
        if (parentCompanyDistributionPerSector == null) {
          parentCompanyDistributionPerSector = new ReportingCompaniesDistributionDto(
              gicsDto.getParent().getName(), companyDistributionPerSector);
          parentCompanyDistributionPerSector.addToNodes(companyDistributionPerSector);

          nextLevelOfCompanyPerSector.put(gicsDto.getParent(), parentCompanyDistributionPerSector);
        } else {
          parentCompanyDistributionPerSector.addToNodes(companyDistributionPerSector);
          parentCompanyDistributionPerSector.addToNbOfCompanies(companyDistributionPerSector);
        }
      }

    }
    return nextLevelOfCompanyPerSector;
  }

  @Override
  @Transactional
  public List<ReportingCompaniesDistributionDto> getCompaniesDistributionByCountry(
      ReportingFilterDto filter) {
    List<ReportingCompaniesDistributionDto> companiesDistributionPerCountryStats = new ArrayList<>();
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    HashMap<LocationDto, ReportingCompaniesDistributionDto> companiesByAllCountriesMap = new HashMap<>();
    HashMap<LocationDto, ReportingCompaniesDistributionDto> companiesBySubRegionMap;
    HashMap<LocationDto, ReportingCompaniesDistributionDto> companiesByRegionMap;
    HashMap<LocationDto, List<Long>> countedCompaniesByRegionMap = new HashMap<>();
    Company company = null;
    for (Deal deal : deals) {
      company = deal.getCompany();
      if (company.getDynamicCompanyStatus().equals(CompanyDynamicStatusEnum.IN_PORTFOLIO)
          || company.getDynamicCompanyStatus().equals(CompanyDynamicStatusEnum.EXITED)) {
        for (LocationParticipation participation : company.getCountriesParticipationOfOperations()) {
          LocationDto locationDto = locationMapper.locationToLocationDto(
              participation.getLocation());
          ReportingCompaniesDistributionDto companyPerSector = new ReportingCompaniesDistributionDto(
              locationDto.getName(), company);
          if (companiesByAllCountriesMap.get(locationDto) == null) {
            companiesByAllCountriesMap.put(locationDto, companyPerSector);
            List<Long> companyIds = new ArrayList<>();
            companyIds.add(company.getId());
            countedCompaniesByRegionMap.put(locationDto, companyIds);
          } else {
            if (!countedCompaniesByRegionMap.get(locationDto).contains(company.getId())) {
              companiesByAllCountriesMap.get(locationDto).addToNbOfCompanies(companyPerSector);
              countedCompaniesByRegionMap.get(locationDto).add(company.getId());
            }
          }
        }
      }
    }
    if (!companiesByAllCountriesMap.isEmpty()) {
      companiesBySubRegionMap = buildNextLevelOfCompaniesPerCountryTree(companiesByAllCountriesMap);
      companiesByRegionMap = buildNextLevelOfCompaniesPerCountryTree(companiesBySubRegionMap);
      for (Map.Entry<LocationDto, ReportingCompaniesDistributionDto> entry : companiesByRegionMap.entrySet()) {
        companiesDistributionPerCountryStats.add(entry.getValue());
      }
    }
    return companiesDistributionPerCountryStats;
  }

  @Transactional
  public HashMap<LocationDto, ReportingCompaniesDistributionDto> buildNextLevelOfCompaniesPerCountryTree(
      HashMap<LocationDto, ReportingCompaniesDistributionDto> companiesByCountryMap) {
    HashMap<LocationDto, ReportingCompaniesDistributionDto> nextLevelOfCompanyPerCountry = new HashMap<>();
    ReportingCompaniesDistributionDto parentCompanyDistributionPerCountry;
    LocationDto locationDto;
    ReportingCompaniesDistributionDto companyDistributionPerCountry;
    for (Map.Entry<LocationDto, ReportingCompaniesDistributionDto> entry : companiesByCountryMap.entrySet()) {
      locationDto = entry.getKey();
      companyDistributionPerCountry = entry.getValue();
      parentCompanyDistributionPerCountry = nextLevelOfCompanyPerCountry.get(
          locationDto.getParent());
      if (parentCompanyDistributionPerCountry == null) {
        parentCompanyDistributionPerCountry = new ReportingCompaniesDistributionDto(
            locationDto.getParent().getName(), companyDistributionPerCountry);
        parentCompanyDistributionPerCountry.addToNodes(companyDistributionPerCountry);

        nextLevelOfCompanyPerCountry.put(locationDto.getParent(),
            parentCompanyDistributionPerCountry);
      } else {
        parentCompanyDistributionPerCountry.addToNodes(companyDistributionPerCountry);
        parentCompanyDistributionPerCountry.addToNbOfCompanies(companyDistributionPerCountry);
      }
    }
    return nextLevelOfCompanyPerCountry;
  }

  @Override
  @Transactional
  public List<ReportingDealsDistributionDto> getDealsDistributionBySector(
      ReportingFilterDto filter) {
    List<ReportingDealsDistributionDto> dealsDistributionPerSectorStats = new ArrayList<>();
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    HashMap<GICSDto, ReportingDealsDistributionDto> dealsByAllSectorsMap = new HashMap<>();
    HashMap<GICSDto, ReportingDealsDistributionDto> dealsByIndustryMap;
    HashMap<GICSDto, ReportingDealsDistributionDto> dealsByGroupIndustryMap;
    HashMap<GICSDto, ReportingDealsDistributionDto> dealsBySectorMap;
    Company company = null;
    for (Deal deal : deals) {
      company = deal.getCompany();
      if (treatedDealStatus.contains(deal.getInvestmentTypeParameter())) {
        for (GICSParticipation participation : company.getSectorsParticipation()) {
          GICSDto gicsDto = gICSMapper.gicsToGICSDto(participation.getSector());
          ReportingDealsDistributionDto companyPerSector = new ReportingDealsDistributionDto(
              gicsDto.getName(), deal);
          if (dealsByAllSectorsMap.get(gicsDto) == null) {
            dealsByAllSectorsMap.put(gicsDto, companyPerSector);
          } else {
            dealsByAllSectorsMap.get(gicsDto).addToNbOfDealTypes(companyPerSector);
          }
        }
      }
    }
    if (!dealsByAllSectorsMap.isEmpty()) {
      dealsByIndustryMap = buildNextLevelOfDealsPerSectorTree(dealsByAllSectorsMap);
      dealsByGroupIndustryMap = buildNextLevelOfDealsPerSectorTree(dealsByIndustryMap);
      dealsBySectorMap = buildNextLevelOfDealsPerSectorTree(dealsByGroupIndustryMap);
      for (Map.Entry<GICSDto, ReportingDealsDistributionDto> entry : dealsBySectorMap.entrySet()) {
        dealsDistributionPerSectorStats.add(entry.getValue());
      }
    }
    return dealsDistributionPerSectorStats;
  }

  @Transactional
  public HashMap<GICSDto, ReportingDealsDistributionDto> buildNextLevelOfDealsPerSectorTree(
      HashMap<GICSDto, ReportingDealsDistributionDto> dealsBySectorMap) {
    HashMap<GICSDto, ReportingDealsDistributionDto> nextLevelOfDealPerSector = new HashMap<>();
    ReportingDealsDistributionDto parentDealDistributionPerSector;
    GICSDto gicsDto;
    ReportingDealsDistributionDto dealDistributionPerSector;
    for (Map.Entry<GICSDto, ReportingDealsDistributionDto> entry : dealsBySectorMap.entrySet()) {
      gicsDto = entry.getKey();
      if (Objects.nonNull(gicsDto.getParent()) && Objects.nonNull(gicsDto.getParent().getName())) {
        dealDistributionPerSector = entry.getValue();
        parentDealDistributionPerSector = nextLevelOfDealPerSector.get(gicsDto.getParent());
        if (parentDealDistributionPerSector == null) {
          parentDealDistributionPerSector = new ReportingDealsDistributionDto(
              gicsDto.getParent().getName(),
              dealDistributionPerSector);
          parentDealDistributionPerSector.addToNodes(dealDistributionPerSector);

          nextLevelOfDealPerSector.put(gicsDto.getParent(), parentDealDistributionPerSector);
        } else {
          parentDealDistributionPerSector.addToNodes(dealDistributionPerSector);
          parentDealDistributionPerSector.addToNbOfDealTypes(dealDistributionPerSector);
        }
      }

    }
    return nextLevelOfDealPerSector;
  }

  @Override
  @Transactional
  public List<ReportingDealsDistributionDto> getDealsDistributionByCountry(
      ReportingFilterDto filter) {
    List<ReportingDealsDistributionDto> dealsDistributionPerSectorStats = new ArrayList<>();
    List<Deal> deals = dealFilterService.getFilteredDeals(filter);
    HashMap<LocationDto, ReportingDealsDistributionDto> companiesByAllCountriesMap = new HashMap<>();
    HashMap<LocationDto, ReportingDealsDistributionDto> companiesBySubRegionMap;
    HashMap<LocationDto, ReportingDealsDistributionDto> companiesByRegionMap;
    Company company = null;
    for (Deal deal : deals) {
      company = deal.getCompany();
      if (treatedDealStatus.contains(deal.getInvestmentTypeParameter())) {
        for (LocationParticipation participation : company.getCountriesParticipationOfOperations()) {
          LocationDto locationDto = locationMapper.locationToLocationDto(
              participation.getLocation());
          ReportingDealsDistributionDto companyPerSector = new ReportingDealsDistributionDto(
              locationDto.getName(), deal);
          if (companiesByAllCountriesMap.get(locationDto) == null) {
            companiesByAllCountriesMap.put(locationDto, companyPerSector);
          } else {
            companiesByAllCountriesMap.get(locationDto).addToNbOfDealTypes(companyPerSector);
          }
        }
      }
    }
    if (!companiesByAllCountriesMap.isEmpty()) {
      companiesBySubRegionMap = buildNextLevelOfDealsPerCountryTree(companiesByAllCountriesMap);
      companiesByRegionMap = buildNextLevelOfDealsPerCountryTree(companiesBySubRegionMap);
      for (Map.Entry<LocationDto, ReportingDealsDistributionDto> entry : companiesByRegionMap.entrySet()) {
        dealsDistributionPerSectorStats.add(entry.getValue());
      }
    }
    return dealsDistributionPerSectorStats;
  }

  @Override
  public List<ReportingDistributionPerStatusDto> getDealsDistributionPerStatus(
      ReportingFilterDto filter)
      throws WorkflowDefinitionNotFoundException {
    List<ReportingDistributionPerStatusDto> dealsDistributionPerStatusDto = new ArrayList<>();
    List<Deal> deals = dealFilterService.getFilteredDealsIncludingPipeline(
        filter);
    WorkflowDefinition workflowDefinition = workflowDefinitionService.getLastUsedWorkflowDefinition();
    List<String> statusLabelList = new ArrayList<>();
    for (Status status : workflowDefinition.getStatusGroup().getStatus()) {
      statusLabelList.add(status.getLabel());
    }
    for (String statusLabel : statusLabelList) {
      ReportingDistributionPerStatusDto reportingDistributionPerStatusDto = new ReportingDistributionPerStatusDto(
          statusLabel, dealRepository.countDealsByStatusLabel(deals, statusLabel));
      dealsDistributionPerStatusDto.add(reportingDistributionPerStatusDto);
    }
    return dealsDistributionPerStatusDto;
  }

  @Transactional
  public HashMap<LocationDto, ReportingDealsDistributionDto> buildNextLevelOfDealsPerCountryTree(
      HashMap<LocationDto, ReportingDealsDistributionDto> dealsBySectorMap) {
    HashMap<LocationDto, ReportingDealsDistributionDto> nextLevelOfDealPerSector = new HashMap<>();
    ReportingDealsDistributionDto parentDealDistributionPerSector;
    LocationDto locationDto;
    ReportingDealsDistributionDto dealDistributionPerSector;
    for (Map.Entry<LocationDto, ReportingDealsDistributionDto> entry : dealsBySectorMap.entrySet()) {
      locationDto = entry.getKey();
      dealDistributionPerSector = entry.getValue();
      parentDealDistributionPerSector = nextLevelOfDealPerSector.get(locationDto.getParent());

      if (parentDealDistributionPerSector == null) {
        parentDealDistributionPerSector = new ReportingDealsDistributionDto(
            locationDto.getParent().getName(),
            dealDistributionPerSector);
        parentDealDistributionPerSector.addToNodes(dealDistributionPerSector);

        nextLevelOfDealPerSector.put(locationDto.getParent(), parentDealDistributionPerSector);
      } else {
        parentDealDistributionPerSector.addToNodes(dealDistributionPerSector);
        parentDealDistributionPerSector.addToNbOfDealTypes(dealDistributionPerSector);
      }
    }
    return nextLevelOfDealPerSector;
  }
}
