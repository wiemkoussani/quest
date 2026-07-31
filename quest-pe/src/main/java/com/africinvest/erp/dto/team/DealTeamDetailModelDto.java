package com.africinvest.erp.dto.team;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import com.africinvest.erp.agentic.model.deal.TeamMemberModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor


public class DealTeamDetailModelDto {
    DealDetailsModelDTO dealDetails ;
    List<TeamMemberModelDTO> teamMember ;
}
