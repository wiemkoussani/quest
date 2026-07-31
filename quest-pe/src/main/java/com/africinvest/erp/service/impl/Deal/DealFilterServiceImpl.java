package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.reporting.ReportingFilterDto;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.service.Deal.IDealFilterService;
import com.africinvest.utils.SpecificationUtilsService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealFilterServiceImpl implements IDealFilterService {

  private final DealRepository dealRepository;

  private final SpecificationUtilsService specificationUtilsService;

  @Override
  @Transactional
  public List<Deal> getFilteredDeals(ReportingFilterDto filter) {
    List<Long> locationFilter = specificationUtilsService.getLocationFilter(filter.getLocations());
    List<Long> sectorFilter = specificationUtilsService.getSectorFilter(filter.getSectors());
    ResultListWrapper<Deal> deals = dealRepository.calculateReportingFilteredDeals(
        filter.getFunds(),
        filter.getCompanies(), locationFilter, filter.getOfficeInCharge(), filter.getStatus(),
        sectorFilter,
        filter.getOperationTypes(), false, filter.getInvestementRanges(),
        filter.getStartInvestDate(),
        filter.getEndInvestDate(), filter.getStartExitDate(), filter.getEndExitDate(),
        filter.getEAndsCategories(),
        filter.getExitTypes());
    return new ArrayList<>(deals.getResults());
  }

  @Override
  @Transactional
  public List<Deal> getFilteredDealsIncludingPipeline(ReportingFilterDto filter) {
    List<Long> locationFilter = specificationUtilsService.getLocationFilter(filter.getLocations());
    List<Long> sectorFilter = specificationUtilsService.getSectorFilter(filter.getSectors());
    ResultListWrapper<Deal> deals = dealRepository.findReportingFilteredDeals(filter.getFunds(),
        filter.getCompanies(), locationFilter, filter.getOfficeInCharge(), filter.getStatus(),
        sectorFilter,
        filter.getOperationTypes(), true);
    return new ArrayList<>(deals.getResults());
  }

}
