package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.erp.converters.mappers.grantmanagement.InfrastructureExpensesMapper;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.InfrastructureExpenses;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.dto.grantmanagement.InfrastructureExpensesDto;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.InfrastructureExpensesRepository;
import com.africinvest.erp.service.grantmanagement.IInfrastructureExpensesService;
import com.africinvest.erp.service.grantmanagement.IUnlockRequestHistoryService;
import com.africinvest.erp.service.impl.grantmanagement.process.GrantProcessLauncher;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@AllArgsConstructor
@Service
public class InfrastructureExpensesServiceImpl implements IInfrastructureExpensesService {

  private static final String GRANT_TASK_NOTIFICATION_EMAIL_TEMPLATE = "Grant Task Notification";
  private final InfrastructureExpensesRepository infrastructureExpensesRepository;
  private final InfrastructureExpensesMapper infrastructureExpensesMapper;
  private final GrantProcessLauncher grantProcessLauncher;
  private final IUnlockRequestHistoryService unlockRequestHistoryService;
  private final GrantRepository grantRepository;

  @Override
  public InfrastructureExpensesDto getGrant(Long id) {
    InfrastructureExpenses grant = findById(id);
    return infrastructureExpensesMapper.infrastructureExpensestoInfrastructureExpensesDto(grant);
  }

  @Override
  public InfrastructureExpensesDto updateInfraStructureExpenses(InfrastructureExpensesDto dto) {
    InfrastructureExpenses infrastructureExpenses = infrastructureExpensesRepository.getReferenceById(dto.getId());
    infrastructureExpenses.setGrantToBeAwarded(dto.getGrantToBeAwarded());
    infrastructureExpenses.setTotalAmountOfInfrastructureWorks(dto.getTotalAmountOfInfrastructureWorks());
    infrastructureExpenses.setGovernmentCoverageOfInfrastructureExpenses(dto.getGovernmentCoverageOfInfrastructureExpenses());
    return infrastructureExpensesMapper.infrastructureExpensestoInfrastructureExpensesDto(infrastructureExpensesRepository.save(infrastructureExpenses));
  }

  @Override
  public void launchInfraStructureExpensesProcessFirstBloc(Long id) {
    Optional<FtiGrant> ftiGrant = grantRepository.findById(id);
    Set<UnlockRequestHistory> unlockRequestHistorySet = new HashSet<>();
    if (ftiGrant.isPresent()) {
      UnlockRequestHistory unlockRequestHistory = unlockRequestHistoryService.createUnlockRequestHistory(GrantStatusEnum.FIRST_UNLOCK_REQUEST);
      UnlockRequestHistory savedUnlockRequestHistory = unlockRequestHistoryService.save(unlockRequestHistory);
      UnlockRequestHistory unlockRequestHistoryWithLaunchedSteps = grantProcessLauncher.launchInfraStructureProcess(savedUnlockRequestHistory, ftiGrant.get());
      unlockRequestHistorySet.add(unlockRequestHistoryWithLaunchedSteps);
      unlockRequestHistoryService.setUnlockRequestHistoryToRelatedGrant(ftiGrant.get(), unlockRequestHistorySet);
      grantProcessLauncher.sendTaskEmailNotification(GRANT_TASK_NOTIFICATION_EMAIL_TEMPLATE, unlockRequestHistoryWithLaunchedSteps.getSteps().get(0));
    }
  }

  @Override
  public void launchInfraStructureExpensesProcessSecondBloc(Long id) {
    Optional<FtiGrant> ftiGrant = grantRepository.findById(id);
    Set<UnlockRequestHistory> unlockRequestHistorySet = new HashSet<>();
    if (ftiGrant.isPresent()) {
      UnlockRequestHistory unlockRequestHistory = unlockRequestHistoryService.createUnlockRequestHistory(GrantStatusEnum.SECOND_UNLOCK_REQUEST);
      UnlockRequestHistory savedUnlockRequestHistory = unlockRequestHistoryService.save(unlockRequestHistory);
      UnlockRequestHistory unlockRequestHistoryWithLaunchedSteps = grantProcessLauncher.launchInfraStructureProcess(savedUnlockRequestHistory, ftiGrant.get());
      unlockRequestHistorySet.add(unlockRequestHistoryWithLaunchedSteps);
      unlockRequestHistoryService.setUnlockRequestHistoryToRelatedGrant(ftiGrant.get(), unlockRequestHistorySet);
      grantProcessLauncher.sendTaskEmailNotification(GRANT_TASK_NOTIFICATION_EMAIL_TEMPLATE, unlockRequestHistoryWithLaunchedSteps.getSteps().get(0));
    }
  }

  public InfrastructureExpenses findById(Long id) {
    return infrastructureExpensesRepository.findById(id).orElse(null);
  }
}
