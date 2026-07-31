package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deal.DealFilterDto;
import com.africinvest.erp.repository.specification.DealSpecification;
import com.africinvest.erp.service.Deal.IDealSpecificationProviderService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.utils.SpecificationUtilsService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DealSpecificationProviderServiceImpl implements IDealSpecificationProviderService {

  private final IWorkflowService workflowService;
  private final SessionBean sessionBean;
  private final SpecificationUtilsService specificationUtilsService;
  private List<String> searchFields =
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
  public DealSpecification getDealSpecification(
      DealFilterDto filter,
      String dealStatus,
      String displayedFollowOn,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(searchFields);
    AIUser currentUser = sessionBean.getUser();
    List<Long> locationFilter = specificationUtilsService.getLocationFilter(filter.getLocations());
    List<Long> sectorFilter = specificationUtilsService.getSectorFilter(filter.getSector());

    return new DealSpecification(
        currentUser,
        dealStatus,
        filter.getFunds(),
        sectorFilter,
        locationFilter,
        filter.getStatus(),
        filter.getOfficeInCharge(),
        filter.getDealTemperature(),
        filter.getAfricinvestSector(),
        workflowService,
        displayedFollowOn);
  }
}
