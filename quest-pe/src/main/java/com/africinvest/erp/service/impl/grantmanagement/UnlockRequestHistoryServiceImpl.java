package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.erp.domain.grantManagement.*;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.UnlockRequestStatusEnum;
import com.africinvest.erp.repository.grantmanagement.*;
import com.africinvest.erp.service.grantmanagement.IUnlockRequestHistoryService;
import java.util.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UnlockRequestHistoryServiceImpl implements IUnlockRequestHistoryService {

  private final RegionalDevelopmentGrantRepository regionalDevelopmentGrantRepository;
  private final EconomicPerformanceRepository economicPerformanceRepository;
  private final EconomicSectorsRepository economicSectorsRepository;
  private final NationalInterestProjectRepository nationalInterestProjectRepository;
  private final PrioritySectorsRepository prioritySectorsRepository;
  private final SustainableDevelopmentRepository sustainableDevelopmentRepository;
  private final IUnlockRequestRepository iUnlockRequestRepository;

  @Override
  public UnlockRequestHistory createUnlockRequestHistory(GrantStatusEnum status) {
    UnlockRequestHistory unlockRequestHistory = new UnlockRequestHistory();
    unlockRequestHistory.setLaunchDate(new Date());
    unlockRequestHistory.setRequestedStatus(status);
    if (status.equals(GrantStatusEnum.DECISION)) {
      unlockRequestHistory.setStatus(UnlockRequestStatusEnum.FINISHED);
    } else {
      unlockRequestHistory.setStatus(UnlockRequestStatusEnum.PENDING);
    }
    return unlockRequestHistory;
  }


  @Override
  public UnlockRequestHistory save(UnlockRequestHistory unlockRequestHistory) {
    return iUnlockRequestRepository.save(unlockRequestHistory);
  }

  @Override
  public void setUnlockRequestHistoryToRelatedGrant(Map<FtiGrant, GrantTypeEnum> mapGrantType, UnlockRequestHistory unlockRequestHistory) {
    for (Map.Entry<FtiGrant, GrantTypeEnum> entry : mapGrantType.entrySet()) {
      if (GrantTypeEnum.REGIONAL_DEVELOPMENT_GRANT.equals(entry.getValue())) {
        RegionalDevelopmentGrant regionalDevelopmentGrant = regionalDevelopmentGrantRepository.findById(entry.getKey().getId())
            .orElse(null);
        if (regionalDevelopmentGrant != null) {
          regionalDevelopmentGrant.getUnlockRequestHistory().add(unlockRequestHistory);
          regionalDevelopmentGrantRepository.save(regionalDevelopmentGrant);
        }
        break;
      }
      if (GrantTypeEnum.ECONOMIC_PERFORMANCE.equals(entry.getValue())) {
        EconomicPerformance economicPerformance = economicPerformanceRepository.findById(entry.getKey().getId()).orElse(null);
        if (economicPerformance != null) {
          economicPerformance.getUnlockRequestHistory().add(unlockRequestHistory);
          economicPerformanceRepository.save(economicPerformance);
        }
        break;
      }
      if (GrantTypeEnum.ECONOMIC_SECTORS.equals(entry.getValue())) {
        EconomicSectors economicSectors = economicSectorsRepository.findById(entry.getKey().getId()).orElse(null);
        if (economicSectors != null) {
          economicSectors.getUnlockRequestHistory().add(unlockRequestHistory);
          economicSectorsRepository.save(economicSectors);
        }
        break;
      }
      if (GrantTypeEnum.NATIONAL_INTEREST_PROJECT.equals(entry.getValue())) {
        NationalInterestProject nationalInterestProject = nationalInterestProjectRepository.findById(entry.getKey().getId()).orElse(null);
        if (nationalInterestProject != null) {
          nationalInterestProject.getUnlockRequestHistory().add(unlockRequestHistory);
          nationalInterestProjectRepository.save(nationalInterestProject);
        }
        break;
      }
      if (GrantTypeEnum.PRIORITY_SECTORS.equals(entry.getValue())) {
        PrioritySectors prioritySectors = prioritySectorsRepository.findById(entry.getKey().getId()).orElse(null);
        if (prioritySectors != null) {
          prioritySectors.getUnlockRequestHistory().add(unlockRequestHistory);
          prioritySectorsRepository.save(prioritySectors);
        }
        break;
      }
      if (GrantTypeEnum.SUSTAINABLE_DEVELOPMENT.equals(entry.getValue())) {
        SustainableDevelopment sustainableDevelopment = sustainableDevelopmentRepository.findById(entry.getKey().getId()).orElse(null);
        if (sustainableDevelopment != null) {
          sustainableDevelopment.getUnlockRequestHistory().add(unlockRequestHistory);
          sustainableDevelopmentRepository.save(sustainableDevelopment);
        }
        break;
      }
    }
  }

  public UnlockRequestHistory getLastUnlockRequestHistoryByStatus(FtiGrant grant, GrantStatusEnum status) {
    List<UnlockRequestHistory> unlockRequestHistoryList = getUnlockRequestHistoryListByStatus(grant, status);

    if (!unlockRequestHistoryList.isEmpty()) {
      UnlockRequestHistory lastUnlockRequest = unlockRequestHistoryList.get(0);
      Date lastDate = lastUnlockRequest.getLaunchDate();
      for (UnlockRequestHistory unlockRequestHistory : unlockRequestHistoryList) {
        if (unlockRequestHistory.getLaunchDate().after(lastDate)) {
          lastDate = unlockRequestHistory.getLaunchDate();
          lastUnlockRequest = unlockRequestHistory;
        }
      }
      return lastUnlockRequest;
    }
    return null;
  }

  @Override
  public UnlockRequestHistory getLastUnlockRequestHistory(FtiGrant grant) {
    UnlockRequestHistory lastUnlockRequestHistory = null;
    lastUnlockRequestHistory = getLastUnlockRequestHistoryByStatus(grant, GrantStatusEnum.SECOND_UNLOCK_REQUEST);
    if (lastUnlockRequestHistory == null) {
      lastUnlockRequestHistory = getLastUnlockRequestHistoryByStatus(grant, GrantStatusEnum.FIRST_UNLOCK_REQUEST);
    }
    return lastUnlockRequestHistory;
  }

  @Override
  public UnlockRequestStatusEnum getProcessStatusFromGrant(FtiGrant grant, GrantStatusEnum status) {
    UnlockRequestHistory lastUnlockRequestHistory = getLastUnlockRequestHistoryByStatus(grant, status);
    if (lastUnlockRequestHistory != null) {
      return lastUnlockRequestHistory.getStatus();
    }
    return null;
  }

  @Override
  public void setUnlockRequestHistoryToRelatedGrant(FtiGrant grant, Set<UnlockRequestHistory> unlockRequestHistorySet) {
    unlockRequestHistorySet.forEach(unlockRequestHistory -> grant.getUnlockRequestHistory().add(unlockRequestHistory));
  }

  public List<UnlockRequestHistory> getUnlockRequestHistoryListByStatus(FtiGrant grant, GrantStatusEnum status) {
    List<UnlockRequestHistory> unlockRequestHistoryList = new ArrayList<>(grant.getUnlockRequestHistory());
    if (grant.getStatus().equals(GrantStatusEnum.DECISION) && unlockRequestHistoryList.size() > 1) {
      return unlockRequestHistoryList.stream()
          .filter(history -> history.getRequestedStatus() == GrantStatusEnum.FIRST_UNLOCK_REQUEST)
          .toList();
    }
    return unlockRequestHistoryList.stream()
        .filter(history -> history.getRequestedStatus() == status)
        .toList();

  }
}
