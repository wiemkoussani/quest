package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.erp.converters.mappers.GrantTeamMapper;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.GrantProcessStep;
import com.africinvest.erp.domain.grantManagement.GrantTeam;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.dto.grantmanagement.GrantTeamDto;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantProcessStepNameEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.GrantTeamRepository;
import com.africinvest.erp.service.grantmanagement.IGrantTeamService;
import com.africinvest.erp.service.grantmanagement.IUnlockRequestHistoryService;
import com.africinvest.erp.service.impl.grantmanagement.process.GrantProcessLauncher;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class GrantTeamServiceImpl implements IGrantTeamService {

  private final GrantTeamMapper grantTeamMapper;
  private final GrantTeamRepository grantTeamRepository;
  private final GrantRepository grantRepository;
  private final IUnlockRequestHistoryService unlockRequestService;
  private final GrantProcessLauncher grantProcessLauncher;

  @Override
  public GrantTeamDto saveGrantTeam(GrantTeamDto grantTeamDto) {
    GrantTeam team = grantTeamMapper.grantTeamDtoToGrantTeam(grantTeamDto);
    GrantTeam savedGrantTeam = grantTeamRepository.save(team);
    Optional<FtiGrant> relatedGrant = grantRepository.findById(grantTeamDto.getGrantId());
    relatedGrant.ifPresent(ftiGrant -> ftiGrant.setTeam(savedGrantTeam));
    GrantTeamDto savedGrantTeamDto = grantTeamMapper.grantTeamToGrantTeamDto(savedGrantTeam);
    relatedGrant.ifPresent(ftiGrant -> savedGrantTeamDto.setGrantId(ftiGrant.getId()));
    triggerRemainingSteps(relatedGrant);
    return savedGrantTeamDto;
  }

  private void triggerRemainingSteps(Optional<FtiGrant> relatedGrant) {

    if (relatedGrant.isEmpty()) {
      return;
    }

    UnlockRequestHistory lastUnlockRequestHistory = unlockRequestService.getLastUnlockRequestHistory(relatedGrant.get());
    GrantProcessStep lastStepNotLaunched = new GrantProcessStep();
    if (lastUnlockRequestHistory != null) {
      List<GrantProcessStep> pendingSteps = lastUnlockRequestHistory.getSteps().stream()
          .filter(step -> step.getProcessStepStateEnum().equals(ProcessInstanceStepStateEnum.PENDING))
          .sorted(Comparator.comparing(step -> step.getName().getValue())).toList();

      if (!relatedGrant.get().getBenefitName().equals(GrantTypeEnum.INFRASTRUCTURE_EXPENSES)) {
        lastStepNotLaunched = pendingSteps.isEmpty() ? null : pendingSteps.get(0);
      } else {
        if (pendingSteps.size() == 6) {
          lastStepNotLaunched = pendingSteps.stream().filter(step -> step.getName().equals(GrantProcessStepNameEnum.UPLOAD_DOCUMENT))
              .findFirst().orElse(null);
        } else {
          lastStepNotLaunched = pendingSteps.isEmpty() ? null : pendingSteps.get(0);
        }
      }
    }
    if (lastStepNotLaunched != null && lastStepNotLaunched.getName() != null) {
      switch (lastStepNotLaunched.getName()) {
        case CHECKLIST_DOCUMENT_VERIFICATION:
          grantProcessLauncher.launchSecondStep(relatedGrant.get(), lastStepNotLaunched);
          break;
        case DATA_VERIFICATION:
          grantProcessLauncher.launchThirdStep(relatedGrant.get(), lastUnlockRequestHistory);
          break;
        case FOLDER_VERIFICATION_FINANCIAL_DIRECTION:
          grantProcessLauncher.launchFourthStep(relatedGrant.get(), lastUnlockRequestHistory);
          break;
        case TRANSFER_ORDER_GENERATION:
          grantProcessLauncher.launchFifthStep(relatedGrant.get(), lastUnlockRequestHistory);
          break;
        case TRANSFER_ORDER_VALIDATION:
          grantProcessLauncher.launchSixthStep(relatedGrant.get(), lastUnlockRequestHistory);
          break;
        case NOTIFY:
          grantProcessLauncher.launchSeventhStep(relatedGrant.get(), lastUnlockRequestHistory);
          break;
        case UPLOAD_DOCUMENT:
          grantProcessLauncher.launchFirstInfraStructureProcessStep(relatedGrant.get(), lastStepNotLaunched);
          break;
        default: {
          System.out.println("Unexpected step name !");
          break;
        }
      }
    }
  }

  @Override
  public GrantTeamDto getTeamByGrantId(Long grantId) {
    GrantTeamDto grantTeam = new GrantTeamDto();
    Optional<FtiGrant> grant = grantRepository.findById(grantId);
    if (grant.isPresent()) {
      FtiGrant retrievedGrant = grant.get();
      grantTeam = grantTeamMapper.grantTeamToGrantTeamDto(retrievedGrant.getTeam());
      return grantTeam;
    }
    return grantTeam;
  }
}
