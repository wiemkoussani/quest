package com.africinvest.erp.controller.notification;

import com.africinvest.erp.service.notification.IChatInvestorNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/notifications/chat/investor")
public class ChatInvestorNotificationController {

  private final IChatInvestorNotificationService chatInvestorNotificationService;

  @GetMapping(value = "/unseen-message-count")
  public ResponseEntity<Long> getUnseenChatMessagesCount(Principal principal) {
    return new ResponseEntity<>(chatInvestorNotificationService.getUnseenChatMessagesCount(principal),
        HttpStatus.OK);
  }

  @PatchMapping(value = "/mark-messages-as-seen")
  public ResponseEntity<Void> markChatMessagesAsSeen(Principal principal) {
    chatInvestorNotificationService.markChatMessagesAsSeen(principal);
    return new ResponseEntity<>(HttpStatus.OK);
  }
}
