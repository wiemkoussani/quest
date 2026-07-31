package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantProcessStepNameEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class GrantProcessStepDto {
  private Long id;
  private GrantProcessStepNameEnum name;
  private ProcessInstanceStepStateEnum processStepStateEnum;
  private String comment;
  private String reasonOfRejection;
  private AIUserDto rejectedBy;
  private List<GrantTaskDto> tasks = new ArrayList<>();
  private Date validationDate;
}
