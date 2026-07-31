package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import java.io.File;
import java.util.List;
import java.util.Map;

public interface IMetricNotificationService {

  void sendErrorNotification(String description, AIUser user);

  void sendSuccessNotification(File file, AIUser user, String title);

  void sendSuccessNotification(File file, AIUser user, String title, String description);

  String getInformationNotification(File file, MetricTemplateInstance dto);

  void sendNoMetricsNotification(AIUser user, Map<String, List<MetricValueDto>> metrics);
}
