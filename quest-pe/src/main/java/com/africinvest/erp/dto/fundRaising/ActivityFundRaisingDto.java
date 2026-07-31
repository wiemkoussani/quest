package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ActivityFundRaisingDto {

  private List<DocumentDto> documents = new ArrayList<>();

  private List<ContactNameDto> externalParticipants;

  private Boolean fundRaising;

  private List<FundNameDto> funds;

  private Long id;

  private List<AIUserDto> internalParticipants;

  private Long introducedDate;

  private AfricinvestEntityDto introducer;

  private List<InvestorNameDto> investors;

  private String notes;

  private List<AfricinvestEntityDto> relatedTo;

  private String subject;

  private ParameterDto type;

  private boolean sendInvitation;

  private Long permissionLevel = 0l;

  public ActivityFundRaisingDto() {
    super();
    this.externalParticipants = new ArrayList<ContactNameDto>();
    this.funds = new ArrayList<FundNameDto>();
    this.internalParticipants = new ArrayList<AIUserDto>();
    this.investors = new ArrayList<InvestorNameDto>();
    this.relatedTo = new ArrayList<AfricinvestEntityDto>();
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof ActivityFundRaisingDto activity) {
      if (activity.getId().equals(this.getId())) {
        isEqual = true;
      }
    }
    return isEqual;
  }

}
