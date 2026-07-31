package com.africinvest.erp.listeners;

import com.africinvest.erp.domain.ExternalEvent.ExternalEvent;
import com.africinvest.erp.service.impl.ExternalEvent.ExternalEventServiceFactory;
import jakarta.persistence.PostRemove;
import java.io.IOException;
import java.security.GeneralSecurityException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ExternalEventListener {

  @Autowired
  private ExternalEventServiceFactory externalEventServiceFactory;

  @PostRemove
  void onPostRemove(ExternalEvent externalEvent) throws GeneralSecurityException, IOException {

//    externalEventServiceFactory
//        .getService(externalEvent.getEventAPIProvider())
//        .deleteEvent(externalEvent.getThirdPartyId(), externalEvent.getCalendarId());
  }
}
