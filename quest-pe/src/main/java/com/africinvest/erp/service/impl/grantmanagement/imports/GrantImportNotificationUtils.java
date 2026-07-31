package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.notification.INotificationService;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@SuppressWarnings("unused")
@Service
@AllArgsConstructor
public class GrantImportNotificationUtils {

  private static final String ImportNotification = "Grant Import Notification";
  private final INotificationService notificationService;
  private final AIUserRepository aiUserRepository;

  private static Object getImportInfo(GrantStatusEnum grantStatusEnum) {
    switch (grantStatusEnum) {
      case DECISION -> {
        return "Importation d'un dossier de décision";
      }
      case FIRST_UNLOCK_REQUEST -> {
        return "Importation d'un dossier de première requête de déblocage";
      }
      case SECOND_UNLOCK_REQUEST -> {
        return "Importation d'un dossier de deuxième requête de déblocage";
      }
      default -> {
        return "Importation du dossier";
      }
    }
  }

  public void sendGrantSuccessNotification(String folderName, GrantStatusEnum grantStatusEnum) {
    List<AIUser> users = aiUserRepository.findUsers();
    for (AIUser user : users) {
      Notification notification = new Notification();
      notification.setUser(user);
      notification.setDate(new Date());
      notification.setStatus(NotificationStatusEnum.SUCCESS);
      notification.setTitle((String) getImportInfo(grantStatusEnum));
      notification.setDescription("L'importation du dossier " + folderName + " a été réalisée avec succès!");
      notificationService.persistThenPush(notification, ImportNotification);
    }
  }

  public void sendGrantFailureNotification(String folderName, GrantStatusEnum grantStatusEnum) {
    List<AIUser> users = aiUserRepository.findUsers();
    for (AIUser user : users) {
      Notification notification = new Notification();
      notification.setUser(user);
      notification.setDate(new Date());
      notification.setStatus(NotificationStatusEnum.ERROR);
      notification.setTitle((String) getImportInfo(grantStatusEnum));
      notification.setDescription("L'importation du dossier " + folderName + " a échoué!");
      notificationService.persistThenPush(notification, ImportNotification);
    }
  }


}
