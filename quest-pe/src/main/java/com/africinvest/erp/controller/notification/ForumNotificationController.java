package com.africinvest.erp.controller.notification;

import com.africinvest.erp.service.notification.IForumNotificationService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/notifications/forum")
public class ForumNotificationController {

  private final IForumNotificationService forumNotificationService;

  @GetMapping(value = "/answers-count")
  public ResponseEntity<Long> getAnswersForumCount(Principal principal) {
    return new ResponseEntity<>(forumNotificationService.getCommentsForumCount(principal),
        HttpStatus.OK);
  }

  @GetMapping(value = "/user-mentions-count")
  public ResponseEntity<Long> getUserMentionsCount(Principal principal) {
    return new ResponseEntity<>(forumNotificationService.getUserMentionsCount(principal),
        HttpStatus.OK);
  }
}
