package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.DealOverviewMapper;
import com.africinvest.erp.domain.committee.CommitteMembership;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TeamGroup;
import com.africinvest.erp.domain.workflow.TeamMember;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.dto.deal.OverviewDealDto;
import com.africinvest.erp.dto.reporting.BoardPortalDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.CommitteeMembershipTypeEnum;
import com.africinvest.erp.enumerations.TeamMemberType;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.service.Deal.IDealPortfolioPortalOverviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DealPortfolioPortalOverviewServiceImpl implements IDealPortfolioPortalOverviewService {

  private final DealRepository dealRepository;

  private final DealOverviewMapper dealOverviewMapper;

  private final AIUserMapper aiUserMapper;

  private final CompanyMapper companyMapper;


  @Override
  @Transactional
  public BoardPortalDto getBoardOfDirectors(Long dealId) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    BoardPortalDto boardsDto = new BoardPortalDto();
    Long totalSeats = (long) 0;
    if (deal != null) {
      if (deal.getCompany() != null) {
        for (CommitteMembership member : deal.getCompany().getCommiteMembers()) {
          if (member.getType() != null && member.getType().equals(CommitteeMembershipTypeEnum.DIRECTOR)) {
            totalSeats += 1;
          }
        }
        boardsDto.setTotalNbOfSeats(totalSeats);
      }
      int nbrBoardTeam = 0;
      List<String> multipleTeamMember = new ArrayList<>();
      for (TeamGroup teamGroup : deal.getDynamicLifeCycle().getWorkflowDefinition()
          .getCustomWorkflow()
          .getTeamDefinition()
          .getTeamGroupList()) {
        for (TeamMember teamMember : teamGroup.getTeamMemberList()) {
          if (teamMember.getBoardMember() != null && teamMember.getBoardMember()) {
            System.out.println(teamMember.getBoardMember());
            if (teamMember.getType() == TeamMemberType.Simple) {
              System.out.println(teamMember.getType());
              nbrBoardTeam++;
            } else {
              System.out.println(teamMember.getType());
              multipleTeamMember.add(teamMember.getLabel());
            }
          }
        }
        if (!multipleTeamMember.isEmpty()) {
          for (String label : multipleTeamMember) {
            for (TeamMemberInstance teamMember : deal.getDynamicDealTeam().getTeamMembers()) {
              if (teamMember.getTeamMember().getLabel().equals(label)) {
                nbrBoardTeam++;
              }
            }
          }
        }
      }
      boardsDto.setNbOfBoardSeats((long) nbrBoardTeam);
      if (deal.getTeam() != null) {
        String boardLeads = "";
        for (AIUser rep : deal.getTeam().getBoardRepresentatives()) {
          if (deal.getTeam().getBoardRepresentatives().indexOf(rep) == 0) {
            boardLeads += rep.getFirstName() + " " + rep.getLastName();
          } else {
            boardLeads += ", " + rep.getFirstName() + " " + rep.getLastName();
          }
        }
        boardsDto.setBoardRepsLeads(boardLeads);
      }
    }
    Map<String, List<AIUserDto>> boardDealTeam = new HashMap<>();
    for (TeamMemberInstance teamMemberInstance : deal.getDynamicDealTeam().getTeamMembers()) {
      if (teamMemberInstance.getTeamMember().getBoardMember()) {
        if (boardDealTeam.get(teamMemberInstance.getTeamMember().getLabel()) == null) {
          List<AIUserDto> teams = new ArrayList<>();
          teams.add(aiUserMapper.aiUserToSimpleAIUserDto(teamMemberInstance.getConcreteUser()));
          boardDealTeam.put(teamMemberInstance.getTeamMember().getLabel(), teams);
        } else {
          boardDealTeam.get(teamMemberInstance.getTeamMember().getLabel())
              .add(aiUserMapper.aiUserToSimpleAIUserDto(teamMemberInstance.getConcreteUser()));
        }
      }
    }
    boardsDto.setBoardRepDealTeams(boardDealTeam);
    return boardsDto;
  }


  @Override
  @Transactional
  public OverviewDealDto getOverview(Long dealId) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    OverviewDealDto overviewDeal = new OverviewDealDto();
    overviewDeal.setCompany(companyMapper.companyToCompanyOverviewDto(deal.getCompany()));
    overviewDeal.setDeal(dealOverviewMapper.dealToDealOverviewDto(deal));
    return overviewDeal;
  }
}
