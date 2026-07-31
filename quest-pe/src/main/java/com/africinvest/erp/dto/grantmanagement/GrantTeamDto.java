package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class GrantTeamDto {

  private Long id;
  private List<AIUserDto> investmentSupportManager = new ArrayList<>();
  private List<AIUserDto> financialDirector = new ArrayList<>();
  private AIUserDto generalDirector;
  private Long grantId;
}
