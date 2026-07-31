package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.DealTeam;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface DealTeamRepository extends CrudRepository<DealTeam, Long>,
    RevisionRepository<DealTeam, Long, Integer> {

}
