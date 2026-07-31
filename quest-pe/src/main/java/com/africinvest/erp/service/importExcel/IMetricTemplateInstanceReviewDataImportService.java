package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import java.io.File;
import org.springframework.transaction.annotation.Transactional;

public interface IMetricTemplateInstanceReviewDataImportService {


  @Transactional
  void importMetricTemplateInstanceReviews(File file, AIUser user, String category,
      Long companyId, MetricFilterDto filter);
}
