package com.africinvest.erp.service.impl.dealAndCompanyOpportunity;


import com.africinvest.erp.beans.CompanyPortalSession;
import com.africinvest.erp.converters.mappers.DealOpportunityMapper;
import com.africinvest.erp.converters.mappers.StatusHistoryMapper;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.CompanyOpportunity;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.deal.DealNameCheckDto;
import com.africinvest.erp.dto.dealAndCompanyOpportunity.DealOpportunityDto;
import com.africinvest.erp.dto.task.StatusHistoryDto;
import com.africinvest.erp.repository.dealAndCompanyOpportunity.CompanyOpportunityRepository;
import com.africinvest.erp.repository.dealAndCompanyOpportunity.DealOpportunityRepository;
import com.africinvest.erp.repository.task.TaskOpportunityDefinitionRepository;
import com.africinvest.erp.service.dealAndCompanyOpportunity.IDealOpportunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class DealOpportunityServiceImpl implements IDealOpportunityService {

  private final DealOpportunityRepository dealOpportunityRepository;

  private final CompanyPortalSession companyPortalSession;

  private final DealOpportunityMapper dealOpportunityMapper;

  private final CompanyOpportunityRepository companyOpportunityRepository;

  private final TaskOpportunityDefinitionRepository taskOpportunityDefinitionRepository;

  private final StatusHistoryMapper statusHistoryMapper;


  @Override
  public ResultListWrapper<DealDetailsDto> getDealOpportunityBySicarCompany(int page, int itemPerPage) {
    CompanyPortalUser userSession = companyPortalSession.getUser();
    Long companyId = userSession.getCompany().getId();

    List<DealOpportunity> dealOpportunityList = dealOpportunityRepository
        .findBySicarCompanyIdOrderByIdDesc(companyId, PageRequest.of(page - 1, itemPerPage))
        .getContent();

    List<DealDetailsDto> dealOpportunityDtoList = dealOpportunityList
        .stream()
        .map(dealOpportunityMapper::dealOpportunityToDealDetailsDto)
        .toList();

    return new ResultListWrapper<>(dealOpportunityRepository.countBySicarCompanyId(companyId), dealOpportunityDtoList);
  }

  @Override
  public DealDetailsDto getRejectedDealOpportunityByRejectedCompany(Long id) {
    CompanyOpportunity companyOpportunity = companyOpportunityRepository.findById(id).orElse(null);
    DealOpportunity dealOpportunity = companyOpportunity.getDealOpportunities().get(0);

    return dealOpportunityMapper.dealOpportunityToDealDetailsDto(dealOpportunity);
  }

  @Override
  public List<StatusHistoryDto> getDealOpportunityStatusHistory(Long dealId) {
    return taskOpportunityDefinitionRepository.findByDealOpportunityId(dealId).getTaskOpportunityDefinitionStatusHistories().stream().map(statusHistoryMapper::taskOpportunityDefinitionStatusHistoryToStatusHistoryDto).toList();
  }

  @Override
  public Boolean checkDealOpportunityExistence(DealNameCheckDto dealNameCheckDto) {
    long dealCount;
    Long dealFstInvesmentCount = dealOpportunityRepository.countDealByFundIdAndCompanyShortNameAndSicarCompany(
        dealNameCheckDto.getFirstInvestmentId(),
        dealNameCheckDto.getShortName(),
        companyPortalSession.getUser().getCompany());
    Long dealScdInvesmentCount = dealOpportunityRepository.countDealByScdFundIdAndCompanyShortNameAndSicarCompany(
        dealNameCheckDto.getFirstInvestmentId(),
        dealNameCheckDto.getShortName(),
        companyPortalSession.getUser().getCompany());
    if (Boolean.TRUE.equals(dealNameCheckDto.getIsCoInvestment())) {
      dealFstInvesmentCount += dealOpportunityRepository.countDealByFundIdAndCompanyShortNameAndSicarCompany(
          dealNameCheckDto.getSecondInvestmentId(),
          dealNameCheckDto.getShortName(),
          companyPortalSession.getUser().getCompany());
      dealScdInvesmentCount += dealOpportunityRepository.countDealByScdFundIdAndCompanyShortNameAndSicarCompany(
          dealNameCheckDto.getSecondInvestmentId(),
          dealNameCheckDto.getShortName(),
          companyPortalSession.getUser().getCompany());
    }
    dealCount = dealFstInvesmentCount + dealScdInvesmentCount;
    return dealCount > 0;
  }

}
