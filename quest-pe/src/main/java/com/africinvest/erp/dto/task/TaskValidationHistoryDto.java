package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.dealAndCompanyOpportunity.UserEvaluationDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TaskValidationHistoryDto {
  private Date receptionDate;
  private String sicarShortName;
  private String companyOpportunityShortName;
  private String fundName;
  private String status;
  private List<UserEvaluationDto> evaluations;
  private String userValidatorName;
  private String comment;
  private Date validateDate;
  private String reasonOfRejection;
  private String uniqueIdentifier;

}
