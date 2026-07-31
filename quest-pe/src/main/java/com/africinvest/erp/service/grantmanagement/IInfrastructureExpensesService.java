package com.africinvest.erp.service.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.InfrastructureExpensesDto;

public interface IInfrastructureExpensesService {
  InfrastructureExpensesDto getGrant(Long id);

  InfrastructureExpensesDto updateInfraStructureExpenses(InfrastructureExpensesDto dto);

  void launchInfraStructureExpensesProcessFirstBloc(Long id);

  void launchInfraStructureExpensesProcessSecondBloc(Long id);
}
