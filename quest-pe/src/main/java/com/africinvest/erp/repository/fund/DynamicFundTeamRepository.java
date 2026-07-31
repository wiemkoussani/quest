package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.DynamicFundTeam;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface DynamicFundTeamRepository extends CrudRepository<DynamicFundTeam, Long>,
    RevisionRepository<DynamicFundTeam, Long, Integer> {


  @EntityGraph(attributePaths = "teamMembers")
  @Query("select d from DynamicFundTeam d")
  List<DynamicFundTeam> findAllEager();
}
