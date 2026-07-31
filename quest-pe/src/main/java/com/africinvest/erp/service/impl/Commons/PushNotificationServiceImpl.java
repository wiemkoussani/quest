package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.beans.CompanyPortalSession;
import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.beans.PushNotificationContext;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.commons.PushNotificationSeeable;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.DynamicMoreInformationRequest;
import com.africinvest.erp.domain.workflow.DynamicValidationRequest;
import com.africinvest.erp.dto.commons.PushNotificationMessage;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import java.lang.reflect.InvocationTargetException;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
@RequiredArgsConstructor
public class PushNotificationServiceImpl implements IPushNotificationService {

  private final PushNotificationContext pushNotificationContext;

  private final SessionBean sessionBean;

  private final CompanyPortalSession companyPortalSession;

  private final InvestorPortalSession investorPortalSession;

  @Override
  public SseEmitter createEventEmitter() {
    return pushNotificationContext.createEventEmitter(sessionBean.getUserId() + QuestAppTypeEnum.ERP.toString());
  }

  @Override
  public SseEmitter createEventEmitterByCompanyPortal() {
    return pushNotificationContext.createEventEmitter(companyPortalSession.getUser().getId() + QuestAppTypeEnum.COMPANY.toString());
  }

  @Override
  public SseEmitter createEventEmitterByInvestorPortal() {
    return pushNotificationContext.createEventEmitter(investorPortalSession.getUser().getId() + QuestAppTypeEnum.INVESTOR.toString());
  }

  @Override
  public void pushToUserAfterTransactionCommit(final String userId,
      final PushNotificationMessage pushNotificationMessage) {
    pushNotificationContext.pushToUserAfterTransactionCommit(userId, pushNotificationMessage);
  }

  @Override
  public void pushToUserAfterTransactionCommit(final String userId, String eventType,
      String message) {
    PushNotificationMessage pushNotificationMessage = new PushNotificationMessage(eventType,
        message);
    pushNotificationContext.pushToUserAfterTransactionCommit(userId, pushNotificationMessage);
  }

  @Override
  public void pushToUser(final String userId, String eventType, String message) {
    PushNotificationMessage pushNotificationMessage = new PushNotificationMessage(eventType,
        message);
    pushNotificationContext.pushToUser(userId, pushNotificationMessage);
  }

  @Override
  public void broadcastAfterTransactionCommit(AIUser broadcaster, String eventType) {
    PushNotificationMessage pushNotificationMessage = new PushNotificationMessage(eventType, "");
    pushNotificationContext.broadcastAfterTransactionCommit(broadcaster, pushNotificationMessage);
  }

  @Scheduled(fixedDelayString = "${delay.fifteen.seconds}")
  @Override
  public void contextRoutine() {
    pushNotificationContext.sendHeartBeat();
    pushNotificationContext.messagePoolEmit();
  }

  @Override
  public PushNotificationSeeable createSeeable(
      Class<? extends PushNotificationSeeable> seeableClass, AIUser receiver)
      throws NullPointerException, NoSuchMethodException, IllegalAccessException, InvocationTargetException,
      InstantiationException {
    PushNotificationSeeable result = null;
    if (seeableClass == DynamicValidationRequest.class) {
      DynamicValidationRequest dynamicValidationRequest = (DynamicValidationRequest) seeableClass.getConstructor()
          .newInstance();
      PushNotificationMessage pushNotificationMessage = new PushNotificationMessage("newTask",
          "New Task Received");
      pushToUserAfterTransactionCommit(receiver.getId() + QuestAppTypeEnum.ERP.toString(), pushNotificationMessage);
      result = dynamicValidationRequest;
    }
    if (seeableClass == DynamicMoreInformationRequest.class) {
      DynamicMoreInformationRequest infoRequest = (DynamicMoreInformationRequest) seeableClass.getConstructor()
          .newInstance();
      PushNotificationMessage pushNotificationMessage = new PushNotificationMessage("newTask",
          "New Task Received");
      pushToUserAfterTransactionCommit(receiver.getId() + QuestAppTypeEnum.ERP.toString(), pushNotificationMessage);
      result = infoRequest;
    }
    if (result == null) {
      throw new NullPointerException();
    }
    return result;
  }
}
