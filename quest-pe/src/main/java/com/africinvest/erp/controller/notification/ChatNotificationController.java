package com.africinvest.erp.controller.notification;

import com.africinvest.erp.service.notification.IChatNotificationService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/notifications/chat")
public class ChatNotificationController {

  private final IChatNotificationService chatNotificationService;

  @GetMapping(value = "/unseen-message-count")
  public ResponseEntity<Long> getUnseenChatMessagesCount(Principal principal) {
    return new ResponseEntity<>(chatNotificationService.getUnseenChatMessagesCount(principal),
        HttpStatus.OK);
  }

  @PatchMapping(value = "/mark-messages-as-seen")
  public ResponseEntity<Void> markChatMessagesAsSeen(Principal principal) {
    chatNotificationService.markChatMessagesAsSeen(principal);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
