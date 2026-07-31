package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.dto.task.TaskDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.grantmanagement.GrantTeamRoleEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class GrantTaskDto extends TaskDto {
  private AIUserDto concernedUser;
  private List<DocumentValidationDto> documentValidation = new ArrayList<>();
  private GrantTeamRoleEnum role;
  private Boolean validation;
  private boolean seen;
}
