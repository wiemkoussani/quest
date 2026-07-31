package com.africinvest.erp.beans;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.PushNotificationMessage;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Component
public class PushNotificationContext {

  private Map<String, List<SseEmitter>> register = new ConcurrentHashMap<>();

  private Map<String, List<PushNotificationMessage>> messagePool = new ConcurrentHashMap<>();

  public Map<String, List<SseEmitter>> getRegister() {
    return register;
  }

  public void setRegister(Map<String, List<SseEmitter>> register) {
    this.register = register;
  }

  public Map<String, List<PushNotificationMessage>> getMessagePool() {
    return messagePool;
  }

  public void setMessagePool(Map<String, List<PushNotificationMessage>> messagePool) {
    this.messagePool = messagePool;
  }

  public SseEmitter createEventEmitter(String userId) {
    final SseEmitter result = new SseEmitter();
    add(userId, result);
    result.onCompletion(new ClearRegisterCallBack(userId, result));
    result.onTimeout(new ClearRegisterCallBack(userId, result));
    return result;
  }

  public void add(String userId, SseEmitter eventEmitter) {
    addEmitterToRegister(userId, eventEmitter);
    initMessagePoolForUser(userId);
  }

  private void initMessagePoolForUser(String userId) {
    messagePool.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>());
  }

  private void addEmitterToRegister(String userId, SseEmitter eventEmitter) {
    register.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>()).add(eventEmitter);
  }

  public void pushToUserAfterTransactionCommit(final String userId,
      final PushNotificationMessage pushNotificationMessage) {
    try {
      TransactionSynchronizationManager.registerSynchronization(
          new TransactionSynchronizationAdapter() {
            public void afterCommit() {
              sendEvent(userId, pushNotificationMessage);
            }
          });
    } catch (IllegalStateException e) {
      sendEvent(userId, pushNotificationMessage);
    }
  }

  public void pushToUser(final String userId,
      final PushNotificationMessage pushNotificationMessage) {
    sendEvent(userId, pushNotificationMessage);
  }

  public void broadcastAfterTransactionCommit(AIUser broadcaster,
      final PushNotificationMessage pushNotificationMessage) {
    TransactionSynchronizationManager.registerSynchronization(
        new TransactionSynchronizationAdapter() {
          public void afterCommit() {
            for (String userId : register.keySet()) {
              if (!(broadcaster.getId() + QuestAppTypeEnum.ERP.toString()).equals(userId)) {
                sendEvent(userId, pushNotificationMessage);
              }
            }
          }
        });
  }

  public void sendHeartBeat() {
    List<SseEmitter> inActiveEmitters = new ArrayList<>();
    for (List<SseEmitter> aUserEmitters : register.values()) {
      for (SseEmitter anEmitter : aUserEmitters) {
        try {
          anEmitter.send(SseEmitter.event().name("_heartbeat").data(""));
        } catch (Exception e) {
          anEmitter.completeWithError(e);
          inActiveEmitters.add(anEmitter);
        }
      }
    }
    for (List<SseEmitter> aUserEmitters : register.values()) {
      aUserEmitters.removeAll(inActiveEmitters);
    }
  }

  public void messagePoolEmit() {
    for (String userId : register.keySet()) {
      List<SseEmitter> emitters = register.get(userId);
      if (emitters == null || emitters.isEmpty()) {
        continue;
      }
      List<PushNotificationMessage> pending = messagePool.get(userId);
      if (pending == null || pending.isEmpty()) {
        continue;
      }
      for (PushNotificationMessage msg : new ArrayList<>(pending)) {
        sendEvent(userId, msg, false);
      }
    }
  }

  private void sendEvent(String userId, PushNotificationMessage pushNotificationMessage) {
    sendEvent(userId, pushNotificationMessage, true);
  }

  private void sendEvent(String userId, PushNotificationMessage pushNotificationMessage,
      boolean addToMessagePool) {
    if (addToMessagePool) {
      addToMessagePool(userId, pushNotificationMessage);
    }
    List<SseEmitter> emitters = register.get(userId);
    if (emitters != null && !emitters.isEmpty()) {
      sendNow(userId, pushNotificationMessage);
    }
  }

  private void sendNow(String userId, PushNotificationMessage pushNotificationMessage) {
    List<SseEmitter> inActiveEmitters = new ArrayList<>();
    for (SseEmitter eventEmitter : register.get(userId)) {
      try {
        eventEmitter.send(SseEmitter.event()
            .name(pushNotificationMessage.getEventName())
            .data(pushNotificationMessage.getMessage()));
        messagePool.get(userId).remove(pushNotificationMessage);
      } catch (Exception e) {
        eventEmitter.completeWithError(e);
        inActiveEmitters.add(eventEmitter);
      }
    }
    register.get(userId).removeAll(inActiveEmitters);
  }

  private void addToMessagePool(String userId, PushNotificationMessage pushNotificationMessage) {
    messagePool.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>())
        .add(pushNotificationMessage);
  }

  private void clearRegister(String userId, SseEmitter eventEmitter) {
    eventEmitter.complete();
    List<SseEmitter> emitters = register.get(userId);
    if (emitters != null) {
      emitters.remove(eventEmitter);
    }
  }

  public void debugLog() {
    System.out.println(
        "+----------------------------- REGISTER CONTENT-------------------------------+");
    System.out.println("Total users: " + register.size());
    for (Map.Entry<String, List<SseEmitter>> entry : register.entrySet()) {
      System.out.println("+----------------User: " + entry.getKey() + "-------------------+");
      if (entry.getValue() != null) {
        for (SseEmitter sseEmitter : entry.getValue()) {
          System.out.println(sseEmitter);
        }
      }
    }
    System.out.println(
        "+-----------------------------------------------------------------------------+");
  }

  public class ClearRegisterCallBack implements Runnable {

    private String id;
    private SseEmitter eventEmitter;

    ClearRegisterCallBack(String id, SseEmitter eventEmitter) {
      this.id = id;
      this.eventEmitter = eventEmitter;
    }

    @Override
    public void run() {
      clearRegister(id, eventEmitter);
    }
  }
}