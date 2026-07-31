package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.loan.LocationDto;
import java.util.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeDetailDto {

  private Long id;

  private ParameterDto committeeType;

  private LocationDto location;

  private Date date;

  private String Agenda;

  private List<CommitteeParticipantDto> committeeParticipants;

  private List<DocumentDto> documents;

  private AfricinvestEntityDto fund;

  private AfricinvestEntityDto company;

  private ParameterDto committeeLocation;

  private Set<CommitteeTopicDto> committeeTopics;

  private String teamsLink;

  private DealNameDto deal;


  public CommitteeDetailDto() {
    committeeParticipants = new ArrayList<>();
    documents = new ArrayList<DocumentDto>();
    committeeTopics = new HashSet<CommitteeTopicDto>();
  }
}
