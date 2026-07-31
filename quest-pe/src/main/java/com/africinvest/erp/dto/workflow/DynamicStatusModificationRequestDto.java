package com.africinvest.erp.dto.workflow;

import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.deal.BasicDealDetailsDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DynamicStatusModificationRequestDto {

  private Long id;

  private AIUserDto applicant;

  private BasicDealDetailsDto deal;

  private StatusDto requestedStatus;

  private Boolean validated;

  private Date date;

  private ChecklistDataDto checkListData;

  private TransitionItemDto transitionItem;
}
