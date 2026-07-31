package com.africinvest.erp.service.Commons;

import com.africinvest.erp.domain.commons.PushNotificationSeeable;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.PushNotificationMessage;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.lang.reflect.InvocationTargetException;

public interface IPushNotificationService {

  SseEmitter createEventEmitter();

  SseEmitter createEventEmitterByCompanyPortal();

  SseEmitter createEventEmitterByInvestorPortal();

  void pushToUserAfterTransactionCommit(String userId, String eventType, String message);

  void pushToUserAfterTransactionCommit(String userId,
      final PushNotificationMessage pushNotificationMessage);

  void pushToUser(String userId, String eventType, String message);

  void broadcastAfterTransactionCommit(AIUser broadcaster, String eventType);

  @Scheduled(fixedDelayString = "${delay.fifteen.seconds}")
  void contextRoutine();

  PushNotificationSeeable createSeeable(Class<? extends PushNotificationSeeable> sawableClass,
      AIUser receiver)
      throws NullPointerException, NoSuchMethodException, IllegalAccessException, InvocationTargetException,
      InstantiationException;
}
