package com.africinvest.erp.repository.notice;

import com.africinvest.erp.domain.notice.DrawdownDistributionStats;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface DrawdownDistributionStatsRepository extends
        GenericDeleteRepository<DrawdownDistributionStats, Long>,
    RevisionRepository<DrawdownDistributionStats, Long, Integer> {

  public void deleteByDrawdown_Id(Long id);

}
