package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MoreInformationRequestDto {

  private String answer;

  private AIUserDto applicant;

  private Long date;

  private Long id;

  private String resquestText;

  private ValidationRequestDto validationRequestDto;

  private Boolean archived;

}
