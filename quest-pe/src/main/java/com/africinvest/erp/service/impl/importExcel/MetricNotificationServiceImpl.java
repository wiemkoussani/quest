package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import com.africinvest.erp.repository.task.NotificationRepository;
import com.africinvest.erp.service.importExcel.IMetricNotificationService;
import java.io.File;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class MetricNotificationServiceImpl implements IMetricNotificationService {

  private final NotificationRepository notificationRepository;

  @Override
  public void sendErrorNotification(String description, AIUser user) {
    Notification notification = new Notification("Import Metrics", NotificationStatusEnum.ERROR,
        user, description);
    notificationRepository.save(notification);
  }

  @Override
  public void sendSuccessNotification(File file, AIUser user, String title) {
    Notification notification = new Notification(title, NotificationStatusEnum.SUCCESS, user);
    notification.setDescription("The import of " + file.getName() + " has been successfully made!");
    notificationRepository.save(notification);
  }

  @Override
  public void sendSuccessNotification(File file, AIUser user, String title, String description) {
    Notification notification = new Notification(title, NotificationStatusEnum.SUCCESS, user);
    String detail =
        "The import of " + file.getName() + " has been successfully made!" + description;
    notification.setDescription(detail);
    notificationRepository.save(notification);
  }

  @Override
  public String getInformationNotification(File file, MetricTemplateInstance dto) {
    String information =
        "<br> - The import of the metrics with the identifier " + dto.getPeriod().getIdentifier()
            + " in the file " + file.getName() + " are already exist with company "
            + dto.getCompany().getName()
            + " and template " + dto.getTemplate().getName();
    return information;
  }

  @Override
  public void sendNoMetricsNotification(AIUser user, Map<String, List<MetricValueDto>> metrics) {
    if (metrics.isEmpty()) {
      sendErrorNotification("There is no Excel table in metrics window", user);
      throw new RuntimeException("There is no Excel table in metrics window");
    }
  }


}
