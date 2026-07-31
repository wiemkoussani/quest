package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.DynamicDealTeam;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface DynamicDealTeamRepository extends CrudRepository<DynamicDealTeam, Long>,
    RevisionRepository<DynamicDealTeam, Long, Integer> {

  DynamicDealTeam findByDealId(Long dealId);

  @EntityGraph(attributePaths = "teamMembers")
  @Query("select d from DynamicDealTeam d")
  List<DynamicDealTeam> findAllEager();
}
