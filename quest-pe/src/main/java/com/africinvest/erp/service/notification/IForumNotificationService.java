package com.africinvest.erp.service.notification;

import java.security.Principal;

public interface IForumNotificationService {

  Long getCommentsForumCount(Principal principal);

  Long getUserMentionsCount(Principal principal);
}
