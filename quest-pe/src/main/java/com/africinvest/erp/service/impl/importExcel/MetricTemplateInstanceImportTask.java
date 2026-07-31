package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.DeliverableException;
import com.africinvest.erp.exception.MandatoryFieldException;
import com.africinvest.erp.exception.MultipleValuesFoundException;
import com.africinvest.erp.service.importExcel.IMetricTemplateInstanceDataImportService;
import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MetricTemplateInstanceImportTask implements Runnable {

  private static IMetricTemplateInstanceDataImportService templateDataImportService;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private File file;

  private AIUser user;

  private String category;

  public MetricTemplateInstanceImportTask(File file, AIUser user, String category,
      IMetricTemplateInstanceDataImportService templateDataImportService) {
    this.file = file;
    this.user = user;
    this.category = category;
    this.templateDataImportService = templateDataImportService;
  }

  @Override
  public void run() {
    try {
      this.templateDataImportService.importMetrics(file, user, category);
    } catch (JSONException | IOException | CompanyNotFoundException | MultipleValuesFoundException
             | MandatoryFieldException | DeliverableException | ParseException e) {
      logger.error("An error occurred", e);
    }
  }

}
