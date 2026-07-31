package com.africinvest.erp.repository.shareholding;

import com.africinvest.erp.domain.shareholding.ShareholdingStats;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ShareholdingStatsRepository extends CrudRepository<ShareholdingStats, Long>,
    RevisionRepository<ShareholdingStats, Long, Integer> {

}
