package com.africinvest.erp.service.impl.accessRights;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.fund.DynamicFundTeam;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.repository.deal.DynamicDealTeamRepository;
import com.africinvest.erp.repository.fund.DynamicFundTeamRepository;
import com.africinvest.erp.service.accessRights.ITeamMapService;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class TeamMapServiceImpl implements ITeamMapService {

  private static ConcurrentMap<Long, Set<Long>> fundTeamMap = new ConcurrentHashMap<>();
  private static ConcurrentMap<Long, Set<Long>> dealTeamMap = new ConcurrentHashMap<>();
  private static ConcurrentMap<Long, Set<Long>> teammatesInFundsMap = new ConcurrentHashMap<>();
  private static ConcurrentMap<Long, Set<Long>> teammatesInDealsMap = new ConcurrentHashMap<>();
  private final DynamicDealTeamRepository dynamicDealTeamRepository;
  private final DynamicFundTeamRepository dynamicFundTeamRepository;
  private final boolean generateTableNamingFiles = Boolean.parseBoolean(System.getProperty("database.generateTableNamingFiles.enabled", String.valueOf(false)));
  @PostConstruct
  @Transactional
  public void initRuleMaps() {
    if (generateTableNamingFiles) return;
    dynamicFundTeamRepository.findAllEager().forEach(this::updateFundTeamMap);
    dynamicDealTeamRepository.findAllEager().forEach(this::updateDealTeamMap);
    updateTeammateMap();
  }

  @Async
  @Transactional
  @Override
  public void updateTeammateMap() {
    teammatesInFundsMap = new ConcurrentHashMap<>();
    teammatesInDealsMap = new ConcurrentHashMap<>();
    updateTeammateMapFromTeamMap(fundTeamMap, teammatesInFundsMap);
    updateTeammateMapFromTeamMap(dealTeamMap, teammatesInDealsMap);
  }

  public void updateTeammateMapFromTeamMap(ConcurrentMap<Long, Set<Long>> entityMap, ConcurrentMap<Long, Set<Long>> teammatesMap) {
    for (Map.Entry<Long, Set<Long>> teamEntry : entityMap.entrySet()) {
      Set<Long> teammatesIds = teamEntry.getValue();
      for (Long memberId : teammatesIds) {
        teammatesMap.computeIfAbsent(memberId, k -> new HashSet<>());
        Set<Long> teammateSet = teammatesMap.get(memberId);
        teammateSet.addAll(teammatesIds);
      }
    }
  }

  @Override
  public void deleteFromFundTeamMap(Long id) {
    fundTeamMap.remove(id);
    updateTeammateMap();
  }

  @Override
  public void deleteFromDealTeamMap(Long id) {
    dealTeamMap.remove(id);
    updateTeammateMap();
  }

  @Transactional
  @Override
  public void updateFundTeamMap(DynamicFundTeam dynamicFundTeam) {
    Fund fund = dynamicFundTeam.getFund();
    if (fund != null) {
      Long id = fund.getId();
      Set<Long> teamMemberIds = dynamicFundTeam.getTeamMembers().stream().filter(teamMemberInstance -> teamMemberInstance.isActive())
          .map(TeamMemberInstance::getConcreteUser).map(AIUser::getId).collect(Collectors.toSet());
      fundTeamMap.put(id, teamMemberIds);
    }
    updateTeammateMap();
  }

  @Transactional
  @Override
  public void updateDealTeamMap(DynamicDealTeam dynamicDealTeam) {
    Deal deal = dynamicDealTeam.getDeal();
    if (deal != null && !deal.isDisabled()) {
      Long id = deal.getId();
      Set<Long> teamMemberIds = dynamicDealTeam.getTeamMembers().stream().filter(teamMemberInstance -> teamMemberInstance.isActive())
          .map(TeamMemberInstance::getConcreteUser).map(AIUser::getId).collect(Collectors.toSet());
      dealTeamMap.put(id, teamMemberIds);
    }
    updateTeammateMap();
  }

  @Override
  public Set<Long> getFundTeammatesById(long memberId) {
    Set<Long> teammateIds = teammatesInFundsMap.getOrDefault(memberId, new HashSet<>());
    teammateIds.add(memberId);
    return teammateIds;
  }

  @Override
  public Set<Long> getDealTeammatesById(long memberId) {
    Set<Long> teammateIds = teammatesInDealsMap.getOrDefault(memberId, new HashSet<>());
    teammateIds.add(memberId);
    return teammateIds;
  }

  @Override
  public Set<Long> getFundTeamIds(Long fundId) {
    Set<Long> teammateIds = fundTeamMap.getOrDefault(fundId, new HashSet<>());
    return teammateIds;
  }

  @Override
  public Set<Long> getDealTeamIds(Long dealId) {
    Set<Long> teammateIds = dealTeamMap.getOrDefault(dealId, new HashSet<>());
    return teammateIds;
  }
}
