package com.africinvest.app;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
public class WebSocketEvents {

  @EventListener
  public void handleConnect(SessionConnectEvent event) {
    System.out.println("🔌 STOMP CONNECT received");
  }

  @EventListener
  public void handleConnected(SessionConnectedEvent event) {
    System.out.println("✅ STOMP CONNECTED successfully");
  }

  @EventListener
  public void handleDisconnect(SessionDisconnectEvent event) {
    System.out.println("🔌 STOMP DISCONNECTED");
  }
}
