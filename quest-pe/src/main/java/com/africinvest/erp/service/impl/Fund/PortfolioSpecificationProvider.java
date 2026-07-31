package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.DealCompanyParametersMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import com.africinvest.erp.repository.specification.InPortfolioDealSpecification;
import com.africinvest.erp.service.Fund.IPortfolioSpecificationProvider;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.utils.SpecificationUtilsService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortfolioSpecificationProvider implements IPortfolioSpecificationProvider {

  @Lazy
  private final IWorkflowService workflowService;
  private final SessionBean sessionBean;
  private final DealCompanyParametersMapper dealCompanyParametersMapper;
  private final SpecificationUtilsService specificationUtilsService;

  private List<String> portfolioSearchFields =
      new ArrayList<>(
          Arrays.asList(
              "firstInvestment.investmentEntity.shortName",
              "company.name",
              "company.shortName",
              "currency.name",
              "subStatus.value",
              "hotDeal.value",
              "company.office.officeName",
              "process.currentStatus.name",
              "company.sectors.genericName",
              "company.country.genericName"));

  @Override
  public InPortfolioDealSpecification getInPortfolioDealSpecification(
      DealPortfolioFilterDto filter,
      String displayedFollowOn,
      String portfolioType,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(portfolioSearchFields);
    List<Long> funds = new ArrayList<>();
    List<Office> offices = new ArrayList<>();
    for (AfricinvestEntityDto dto : filter.getFund()) {
      funds.add(dto.getId());
    }
    List<Long> africinvestSector = new ArrayList<>();
    for (ParameterDto dto : filter.getAfricinvestSector()) {
      africinvestSector.add(dto.getId());
    }
    List<Long> locationIds = new ArrayList<>();
    for (RegionDto dto : filter.getCountries()) {
      locationIds.add(dto.getId());
    }
    List<Long> locationFilter = specificationUtilsService.getLocationFilter(locationIds);
    List<Long> sectorIds = new ArrayList<>();
    for (SectorDto dto : filter.getSector()) {
      sectorIds.add(dto.getId());
    }
    List<Long> sectorFilter = specificationUtilsService.getSectorFilter(sectorIds);
    for (OfficeDto dto : filter.getOffices()) {
      offices.add(dealCompanyParametersMapper.officeDtoToOffice(dto));
    }

    return new InPortfolioDealSpecification(
        sessionBean.getUser(),
        sectorFilter,
        funds,
        offices,
        locationFilter,
        filter.getStartInvestDate(),
        filter.getEndInvestDate(),
        filter.getStartExitDate(),
        filter.getEndExitDate(),
        africinvestSector,
        workflowService,
        displayedFollowOn,
        portfolioType);
  }
}
