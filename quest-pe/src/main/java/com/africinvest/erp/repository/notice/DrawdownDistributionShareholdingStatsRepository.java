package com.africinvest.erp.repository.notice;

import com.africinvest.erp.domain.notice.DrawdownDistributionShareholdingStats;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface DrawdownDistributionShareholdingStatsRepository
        extends GenericDeleteRepository<DrawdownDistributionShareholdingStats, Long>,
        RevisionRepository<DrawdownDistributionShareholdingStats, Long, Integer> {
}