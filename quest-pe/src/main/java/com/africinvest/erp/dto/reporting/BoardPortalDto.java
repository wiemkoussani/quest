package com.africinvest.erp.dto.reporting;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BoardPortalDto {

  private Long nbOfBoardSeats;
  private Long totalNbOfSeats;
  private String boardRepsLeads;
  private String boardRepsBackups;
  private Map<String, List<AIUserDto>> boardRepDealTeams;

  public BoardPortalDto() {

  }

}
