package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.task.DynamicValidationRequestDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.DealStatusEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealWorkfowDetailsDto {

  private AIUserDto applicant;

  private DealStatusEnum currentStatus;

  private String requestedStatus;

  private Date date;

  private List<DynamicValidationRequestDto> validationRequest = new ArrayList<DynamicValidationRequestDto>();

  private boolean onHold;

  private boolean dead;
}
