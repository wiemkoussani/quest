package com.africinvest.erp.service.Deal;

import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.dto.task.TaskOpportunityDto;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.specification.DealSpecification;
import java.util.List;

import com.africinvest.erp.views.DealView;
import jakarta.annotation.Nullable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

public interface IDealService {


  Deal saveNewDeal(CompanyDealTeamWrapperDto companyAndDeal)
      throws WorkflowDefinitionIsNotComplete, GlobalFundException, IllegalStatementException, WorkflowDefinitionNotFoundException, FundNotFoundException;

  Deal saveNewDeal(TaskOpportunityDto opportunity)
      throws WorkflowDefinitionIsNotComplete, GlobalFundException, IllegalStatementException, WorkflowDefinitionNotFoundException, FundNotFoundException;


  ResponseEntity<ResultListWrapper<DealViewDto>> getDealPage(String sortField, String order,
      String groupByField, String searchTerm, String dealType, String displayedFollowOn,
      DealFilterDto filter, PageRequest pageRequest);

  List<Deal> getDealForModel(@Nullable List<Long> companyIds, @Nullable List<DealTypeEnum> dealTypes, @Nullable List<String> dealNames, DealFilterDto filter, @Nullable String dealStatus);

  List<String> getDealNamesForModel(@Nullable String dealStatus);

  List<String> getDealStatus();

  DealSpecification getDealSpecification(DealFilterDto filter, String dealStatus,
                                         String displayedFollowOn);


  List<DealNameDto> getAllActiveDeals();


  DealHistoryDto getDealHistory(Long dealId) throws DealNotFoundException;


  void deleteDeal(Long id);


  ResultListWrapper<DealGridDto> getWatchListPage(PageRequest pageRequest,
      SpecificationConfig specificationConfig);


  void updateRelatedEntitiesAfterChangeDealFirstInvestment(Deal deal, Long fundId);


  @Transactional
  List<Deal> findByWordSearchByInvestor(Long investorId, String word);


  String getDealShortName(Long dealId) throws DealNotFoundException;

  List<Deal> findAllDealsByName(String name);


  Deal getDealById(Long dealId);

  List<DealSnapshotDto> findAllActiveDealsSnapshot(String dealType,
                                                     String displayedFollowOn, SpecificationConfig specificationConfig);


  Deal findDealFromRepository(Long dealId, Integer revisionId);


  DealMetricInfoDto getDealMetricInfo(Long dealId);

  Long getDealFundId(Long dealId);

  List<EntityResponseModelDTO<DealMiniModelDTO, DealWorkflowHistoryModelDTO>> getDealHistoriesByName(String dealName);

  List<DealView> getDealViewsByIdIn(Specification specification, PageRequest page);
}
