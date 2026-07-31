package com.africinvest.erp.repository.notice;

import com.africinvest.erp.domain.notice.NoticeReportConfiguration;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface NoticeReportConfigurationRepository extends
        GenericDeleteRepository<NoticeReportConfiguration, Long>,
    RevisionRepository<NoticeReportConfiguration, Long, Integer> {

  public NoticeReportConfiguration findByFundId(Long fundId);

  public void deleteByFundId(Long fundID);
}
