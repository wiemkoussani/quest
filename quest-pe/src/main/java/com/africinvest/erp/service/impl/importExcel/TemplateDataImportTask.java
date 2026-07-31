package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.service.importExcel.IMetricTemplateInstanceDataImportService;
import java.io.File;

public class TemplateDataImportTask implements Runnable {

  private static IMetricTemplateInstanceDataImportService templateDataImportService;

  private File file;

  private AIUser user;

  private String category;

  private MetricFilterDto filter;

  private Long companyId;

  public TemplateDataImportTask(File file, AIUser user, IMetricTemplateInstanceDataImportService service,
      String category) {
    this.file = file;
    this.user = user;
    this.category = category;
    templateDataImportService = service;
  }

  public TemplateDataImportTask(File file, AIUser user, IMetricTemplateInstanceDataImportService service,
      String category, Long companyId, MetricFilterDto filter) {
    this.file = file;
    this.user = user;
    this.category = category;
    this.companyId = companyId;
    this.filter = filter;
    templateDataImportService = service;
  }

  @Override
  public void run() {
    templateDataImportService.importMetricTemplateInstance(this.file, this.user, this.category,
        this.companyId, this.filter);
  }
}
