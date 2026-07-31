package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.domain.commons.EmailDependencies;
import com.africinvest.erp.domain.commons.EmailEmission;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.company.AlertEmailParams;
import com.africinvest.erp.domain.company.ManualAlertNotification;
import com.africinvest.erp.domain.receivable.ManualReceivableNotification;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.receivable.ReceivableEmailParams;
import com.africinvest.erp.enumerations.EmailEmissionStateEnum;
import com.africinvest.erp.enumerations.GenericAlertTypeEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.enumerations.SpecificAlertTypeEnum;
import com.africinvest.erp.repository.commons.EmailEmissionRepository;
import com.africinvest.erp.repository.commons.EmailParamsRepository;
import com.africinvest.erp.repository.company.AlertEmailParamsRepository;
import com.africinvest.erp.repository.company.ManualAlertNotificationRepository;
import com.africinvest.erp.repository.receivable.ManualReceivableNotificationRepository;
import com.africinvest.erp.repository.receivable.ReceivableEmailParamsRepository;
import com.africinvest.erp.service.Commons.IEmailService;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements IEmailService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  private final EmailEmissionRepository emailEmissionRepository;

  private final EmailParamsRepository emailParamsRepository;

  private final AlertNotificationService alertNotificationService;

  private final ManualAlertNotificationRepository manualAlertNotificationRepository;

  private final IPushNotificationService pushNotificationService;

  private final AlertEmailParamsRepository alertEmailParamsRepository;

  private final ReceivableEmailParamsRepository receivableEmailParamsRepository;

  private final ManualReceivableNotificationRepository manualReceivableNotificationRepository;



  @Override
  @Transactional
  public void addScheduledEmail(EmailDependencies dependencies, Date scheduledDate) {
    EmailEmission emailEmission = new EmailEmission();
    emailEmission.setState(EmailEmissionStateEnum.Pending);
    emailEmission.setScheduledDate(scheduledDate);
    emailParamsRepository.save(dependencies.getParams());
    emailEmission.setDependencies(dependencies);
    emailEmissionRepository.save(emailEmission);
  }

  @Override
  @Async
  public void sendNow(String title, Runnable sendLogic) {
    EmailEmission emailEmission = new EmailEmission(title);
    try {
      sendLogic.run();
      emailEmission.setState(EmailEmissionStateEnum.Sent);
      emailEmission.setSentDate(new Date());
    } catch (Exception ex) {
      logger.error("An error occurred", ex);
      emailEmission.setState(EmailEmissionStateEnum.Failed);
    }
    emailEmissionRepository.save(emailEmission);
  }

  @Override
  @Transactional
  @Scheduled(cron = "${cron.emails.at.07}")
  @Scheduled(cron = "${cron.emails.at.12}")
  @Scheduled(cron = "${cron.emails.at.17}")
  public void scheduledEmailAndNotificationRoutine() {
    System.out.println("Email Task");
    List<EmailEmission> emailsToSendNow = emailEmissionRepository.fetchTodayEmailToSend();
    this.sendScheduledEmailsAndNotifications(emailsToSendNow);
  }

  public void sendScheduledEmailsAndNotifications(List<EmailEmission> emailsToSendNow) {
    for (EmailEmission emailEmission : emailsToSendNow) {
      try {
        sendScheduledEmailsAndNotifications(emailEmission);
      } catch (Exception e) {
        System.err.println("Error processing email emission ID: " + emailEmission.getId() + " - " + e.getMessage());
        logger.error("An error occurred", e);
      }
    }
  }

  public void sendScheduledEmailsAndNotifications(EmailEmission emailEmission) {
    EmailDependencies dependencies = emailEmission.getDependencies();
    switch (dependencies.getStrategy()) {
      case Alert:
        try {
          AlertEmailParams paramsById = alertEmailParamsRepository.findById(
              dependencies.getParams().getId()).orElse(null);
          if (paramsById == null) {
            System.err.println("AlertEmailParams not found for ID: " + dependencies.getParams().getId());
            break;
          }

          AlertNotificationFactory<Alert> notificationFactory = new AlertNotificationFactory<>(
              alertNotificationService);
          Alert alert = paramsById.getAlert();
          List<ManualAlertNotification> notifications = (List<ManualAlertNotification>) (List<?>) notificationFactory.createNotifications(
              SpecificAlertTypeEnum.MANUAL, alert);

          List<ManualAlertNotification> newNotifications = new ArrayList<>();
          for (ManualAlertNotification notification : notifications) {
            try {
              Date creationDate = notification.getCreationDate();
              Date startOfDay = getStartOfDay(creationDate);
              Date endOfDay = getEndOfDay(creationDate);
              List<ManualAlertNotification> exists = manualAlertNotificationRepository.findByAlertAndCreationDateSameDay(
                  alert, startOfDay, endOfDay);
              if (exists.isEmpty()) {
                newNotifications.add(notification);
              }
            } catch (Exception e) {
              System.err.println("Error checking notification existence: " + e.getMessage());
            }
          }

          if (!newNotifications.isEmpty()) {
            try {
              manualAlertNotificationRepository.saveAll(newNotifications);
            } catch (Exception e) {
              System.err.println("Error batch saving alert notifications: " + e.getMessage());
              for (ManualAlertNotification notification : newNotifications) {
                try {
                  manualAlertNotificationRepository.save(notification);
                } catch (Exception ex) {
                  System.err.println("Error saving individual alert notification: " + ex.getMessage());
                }
              }
            }
          }

          notifications.forEach(notif -> {
            try {
              if (notif.getGenericType() != null && notif.getGenericType().equals(GenericAlertTypeEnum.ALERT)) {
                this.pushNotificationService.pushToUserAfterTransactionCommit(
                    notif.getValidator().getId() + QuestAppTypeEnum.ERP.toString(), "ReminderNotification",
                    "Reminder Notification Received");
              } else {
                this.pushNotificationService.pushToUserAfterTransactionCommit(
                    notif.getValidator().getId() + QuestAppTypeEnum.ERP.toString(), "AlertNotification", "Alert Notification Received");
              }
            } catch (Exception e) {
              System.err.println("Error pushing notification: " + e.getMessage());
            }
          });

          this.sendAlertEmail(emailEmission);
        } catch (Exception e) {
          System.err.println("Error processing Alert case: " + e.getMessage());
          logger.error("An error occurred", e);
        }
        break;

      case Receivable:
        try {
          ReceivableEmailParams params = receivableEmailParamsRepository.findById(
              dependencies.getParams().getId()).orElse(null);
          if (params == null) {
            System.err.println("ReceivableEmailParams not found for ID: " + dependencies.getParams().getId());
            break;
          }

          AlertNotificationFactory<Receivable> factory = new AlertNotificationFactory<>(
              alertNotificationService);
          Receivable receivable = params.getReceivable();
          List<ManualReceivableNotification> notifs = (List<ManualReceivableNotification>) (List<?>) factory.createNotifications(
              SpecificAlertTypeEnum.MANUAL, receivable);

          List<ManualReceivableNotification> newReceivableNotifications = new ArrayList<>();
          for (ManualReceivableNotification notification : notifs) {
            try {
              Date creationDate = notification.getCreationDate();
              Date startOfDay = getStartOfDay(creationDate);
              Date endOfDay = getEndOfDay(creationDate);
              List<ManualReceivableNotification> exists = manualReceivableNotificationRepository.findByReceivableAndCreationDateSameDay(
                  receivable, startOfDay, endOfDay);
              if (exists.isEmpty()) {
                newReceivableNotifications.add(notification);
              }
            } catch (Exception e) {
              System.err.println("Error checking receivable notification existence: " + e.getMessage());
            }
          }

          if (!newReceivableNotifications.isEmpty()) {
            try {
              manualReceivableNotificationRepository.saveAll(newReceivableNotifications);
            } catch (Exception e) {
              System.err.println("Error batch saving receivable notifications: " + e.getMessage());
              for (ManualReceivableNotification notification : newReceivableNotifications) {
                try {
                  manualReceivableNotificationRepository.save(notification);
                } catch (Exception ex) {
                  System.err.println("Error saving individual receivable notification: " + ex.getMessage());
                }
              }
            }
          }

          notifs.forEach(notif -> {
            try {
              this.pushNotificationService.pushToUserAfterTransactionCommit(
                  notif.getValidator().getId() + QuestAppTypeEnum.ERP.toString(), "ReminderNotification",
                  "Receivable Notification Received");
            } catch (Exception e) {
              System.err.println("Error pushing receivable notification: " + e.getMessage());
            }
          });

          this.sendReceivableEmail(emailEmission);
        } catch (Exception e) {
          System.err.println("Error processing Receivable case: " + e.getMessage());
          logger.error("An error occurred", e);
        }
        break;

      default:
        break;
    }
  }

  private Date getStartOfDay(Date date) {
    Calendar cal = Calendar.getInstance();
    cal.setTime(date);
    cal.set(Calendar.HOUR_OF_DAY, 0);
    cal.set(Calendar.MINUTE, 0);
    cal.set(Calendar.SECOND, 0);
    cal.set(Calendar.MILLISECOND, 0);
    return cal.getTime();
  }

  private Date getEndOfDay(Date date) {
    Calendar cal = Calendar.getInstance();
    cal.setTime(date);
    cal.set(Calendar.HOUR_OF_DAY, 23);
    cal.set(Calendar.MINUTE, 59);
    cal.set(Calendar.SECOND, 59);
    cal.set(Calendar.MILLISECOND, 999);
    cal.add(Calendar.MILLISECOND, 1); // Start of next day
    return cal.getTime();
  }

  private void sendAlertEmail(EmailEmission emailEmission) {
    try {
      emailEmission.setState(EmailEmissionStateEnum.Sent);
      emailEmission.setSentDate(new Date());
    } catch (Exception ex) {
      emailEmission.setState(EmailEmissionStateEnum.Failed);
    }
    emailEmissionRepository.save(emailEmission);
  }

  private void sendReceivableEmail(EmailEmission emailEmission) {
    try {
      emailEmission.setState(EmailEmissionStateEnum.Sent);
      emailEmission.setSentDate(new Date());
    } catch (Exception ex) {
      emailEmission.setState(EmailEmissionStateEnum.Failed);
    }
    emailEmissionRepository.save(emailEmission);
  }
}
