package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundMeetingDto {

  private Long id;
  private Date meetingDate;
  private String description;
  private FundNameDto fund;
  private List<DocumentDto> documents;
  private ParameterDto type;
  private List<AfricinvestEntityDto> relatedTo;
  private List<AfricinvestEntityDto> participants;
  private boolean sendInvitation;

  public FundMeetingDto() {
    this.documents = new ArrayList<DocumentDto>();
    this.relatedTo = new ArrayList<AfricinvestEntityDto>();
    this.participants = new ArrayList<AfricinvestEntityDto>();
  }
}
