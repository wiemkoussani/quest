package com.africinvest.erp.service.Crm;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import java.io.IOException;
import org.springframework.scheduling.annotation.Scheduled;

public interface IContactChangeHandlerService {

  public void manageFollowers(Long contactId, boolean follow);

  @Scheduled(cron = "${cron.schedule.every.fifteen.minutes}")
  public void checkForContactChangeNotifications()
      throws JsonParseException, JsonMappingException, IOException;
}
