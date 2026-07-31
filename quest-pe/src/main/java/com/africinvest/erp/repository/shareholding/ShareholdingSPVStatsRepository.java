package com.africinvest.erp.repository.shareholding;

import com.africinvest.erp.domain.shareholding.ShareholdingSPVStats;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ShareholdingSPVStatsRepository extends CrudRepository<ShareholdingSPVStats, Long>,
    RevisionRepository<ShareholdingSPVStats, Long, Integer> {

}
