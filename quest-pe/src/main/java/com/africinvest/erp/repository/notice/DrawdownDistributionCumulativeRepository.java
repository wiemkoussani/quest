package com.africinvest.erp.repository.notice;

import com.africinvest.erp.domain.notice.DrawdownDistributionCumulative;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface DrawdownDistributionCumulativeRepository
        extends GenericDeleteRepository<DrawdownDistributionCumulative, Long>,
        RevisionRepository<DrawdownDistributionCumulative, Long, Integer> {
}