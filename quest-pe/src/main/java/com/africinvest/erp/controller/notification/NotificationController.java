package com.africinvest.erp.controller.notification;

import com.africinvest.erp.dto.commons.NotificationDto;
import com.africinvest.erp.dto.task.TaskOpportunityNotificationDto;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.service.notification.INotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/notifications")
public class NotificationController {

  private final INotificationService notificationService;

  @GetMapping()
  public ResponseEntity<List<NotificationDto>> getNotifications(Principal principal) {
    try {
      return new ResponseEntity<>(
          notificationService.getNotificationByUser(principal),
          HttpStatus.OK);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @GetMapping("/company-portal")
  public ResponseEntity<List<TaskOpportunityNotificationDto>> getNotificationsByCompanyPortal(Principal principal) {
    try {
      return new ResponseEntity<>(
          notificationService.getNotificationByUserPortal(principal),
          HttpStatus.OK);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @GetMapping(value = "/partial")
  public ResponseEntity<List<NotificationDto>> getPartialNotifications(Principal principal) {
    try {
      return new ResponseEntity<>(
          notificationService.getPartialNotificationByUser(principal), HttpStatus.OK);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @GetMapping(value = "/size")
  public ResponseEntity<Map<String, Long>> getNotificationsNumber(Principal principal) {
    try {
      return new ResponseEntity<>(
          notificationService.getNotificationByUserNumber(principal),
          HttpStatus.OK);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @GetMapping(value = "/company-portal/size")
  public ResponseEntity<Long> getNotificationsNumberByCompanyPortal(Principal principal) {
    try {
      return new ResponseEntity<>(
          notificationService.getNotificationByUserPortalNumber(principal),
          HttpStatus.OK);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }


  @DeleteMapping(value = "/{id}")
  public void deleteNotifications(@PathVariable Long id) {
    notificationService.deleteNotification(id);
  }

  @DeleteMapping(value = "/company-portal/{id}")
  public void deleteNotificationByCompanyPortal(@PathVariable Long id) {
    notificationService.deleteNotificationByCompanyPortal(id);
  }

  @GetMapping(value = "/unseen-count")
  public ResponseEntity<Long> getUnseenNotificationsCount(Principal principal) {
    return new ResponseEntity<>(notificationService.getUnseenNotificationsCount(principal),
        HttpStatus.OK);
  }

  @PatchMapping(value = "/mark-as-seen")
  public ResponseEntity<Void> markAsSeen(Principal principal) {
    notificationService.markAsSeen(principal);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/unseen-message-count")
  public ResponseEntity<Long> getUnseenMessagesCount(Principal principal) {
    return new ResponseEntity<>(notificationService.getUnseenMessagesCount(principal),
        HttpStatus.OK);
  }

  @PatchMapping(value = "/mark-messages-as-seen")
  public ResponseEntity<Void> markMessagesAsSeen(Principal principal) {
    notificationService.markMessagesAsSeen(principal);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/partial/unseen")
  public ResponseEntity<List<NotificationDto>> getPartialUnseenNotifications(Principal principal) {
    try {
      return new ResponseEntity<>(
          notificationService.getPartialUnseenNotificationByUser(principal), HttpStatus.OK);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }


}
