package com.africinvest.erp.service.Deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.deal.DealTeamDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.team.TeamMemberInstanceDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import java.util.List;
import java.util.Map;

public interface IDealTeamService {

  public DealTeamDto getDealTeam(Long dealId) throws DealNotFoundException;

  public List<TeamMemberInstanceDto> getDefaultDealTeam(Long officeId);

  public OfficeDto saveDefaultDealTeam(OfficeDto officeDto);

  public boolean teamDefindedValidation(Long dealId) throws DealNotFoundException;

  public DealTeamDto saveDealTeam(Long dealId, DealTeamDto dealTeam) throws DealNotFoundException;

  public Map<String, List<AIUserDto>> getInvestmentDealTeam(Long dealId)
      throws DealNotFoundException;


  void notifyDealFundTeam(Long investmentEntityDtoId, Deal deal);

  DynamicDealTeam saveDynamicDealTeam(CompanyDealTeamWrapperDto companyAndDeal, Deal deal);
  
  DynamicDealTeam saveDynamicDealTeamWithoutDynamicLinks(List<TeamMemberInstanceDto> teamMemberInstanceDtos, Deal deal);
}
