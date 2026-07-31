package com.africinvest.erp.service.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.RegionalDevelopmentGrantDto;
import org.springframework.transaction.annotation.Transactional;

public interface IRegionalDevelopmentGrantService {

  @Transactional
  RegionalDevelopmentGrantDto saveInfrastructureExpensesGrant(RegionalDevelopmentGrantDto dto);

  boolean checkForExistingInfrastructureExpensesByProjectId(Long id);

  boolean checkForExistingInfrastructureExpensesByGrantId(Long id);

  boolean checkForInfrastructureRightByGrantId(Long id);

  @Transactional
  RegionalDevelopmentGrantDto updateInfrastructureExpensesGrant(RegionalDevelopmentGrantDto dto);

  boolean updateRegionalDevelopmentGrantInfrastructureRight(Long grantId, RegionalDevelopmentGrantDto dto);

  RegionalDevelopmentGrantDto getGrantById(Long id);

}
