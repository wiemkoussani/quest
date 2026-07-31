package com.africinvest.erp.dto.dealAndCompanyOpportunity;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserEvaluationDto {

  private AIUserDto concernedUser;

  private String statusEvaluation;

  private String comment;
}
