package com.africinvest.erp.service.accessRights;

import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.fund.DynamicFundTeam;
import java.util.Set;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Async;


public interface ITeamMapService {

  @Async
  @Transactional
  void updateTeammateMap();

  void deleteFromFundTeamMap(Long id);

  void deleteFromDealTeamMap(Long id);

  @Transactional
  void updateFundTeamMap(DynamicFundTeam dynamicFundTeam);

  @Transactional
  void updateDealTeamMap(DynamicDealTeam dynamicDealTeam);

  Set<Long> getFundTeammatesById(long memberId);

  Set<Long> getDealTeammatesById(long memberId);

  Set<Long> getFundTeamIds(Long fundId);

  Set<Long> getDealTeamIds(Long dealId);
}
