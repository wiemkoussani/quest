package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.ContactChangeDetectorMapper;
import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.EntityChangeLogEvent;
import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.enumerations.EntityChangeLogStatusEnum;
import com.africinvest.erp.enumerations.EntityTypeEnum;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.parameter.EntityChangeLogEventRepository;
import com.africinvest.erp.repository.task.NotificationRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Crm.IContactChangeHandlerService;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContactChangeHandlerServiceImpl implements IContactChangeHandlerService {

  private final ContactRepository contactRepository;

  private final SessionBean sessionBean;

  private final AIUserRepository userRepository;

  private final ContactChangeDetectorMapper contactChangeDetectorMapper;

  private final NotificationRepository notificationRepository;

  private final EntityChangeLogEventRepository entityChangeLogEventRepository;

  private final ContactMapper contactMapper;

  private final DocumentMapper documentMapper;

  @Override
  public void manageFollowers(Long contactId, boolean follow) {
    Contact contact = contactRepository.findById(contactId).orElse(null);
    AIUser currentUser = userRepository.findById(sessionBean.getUserId()).orElse(null);
    if (follow) {
      currentUser.getFollowedContacts().add(contact);
      userRepository.save(currentUser);
    } else {
      if (currentUser.getFollowedContacts().remove(contact)) {
        userRepository.save(currentUser);
      }
    }
  }

  @Override
  @Transactional
  @Scheduled(cron = "${cron.schedule.every.fifteen.minutes}")
  public void checkForContactChangeNotifications() throws IOException {
    ObjectMapper mapper = new ObjectMapper();
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    // Fetch all unprocessed entity change log events for contacts
    List<EntityChangeLogEvent> events = entityChangeLogEventRepository
        .findByEntityTypeAndStatusOrderByModficationDateAsc(EntityTypeEnum.CONTACT,
            EntityChangeLogStatusEnum.NOT_PROCESSED);
    // Group events by contact ID
    Map<Long, List<EntityChangeLogEvent>> eventsByContact = new HashMap<>();
    for (EntityChangeLogEvent event : events) {
      eventsByContact.computeIfAbsent(event.getEntityId(), k -> new ArrayList<>()).add(event);
    }
    // Process events for each contact
    for (Map.Entry<Long, List<EntityChangeLogEvent>> entry : eventsByContact.entrySet()) {
      Long contactId = entry.getKey();
      List<EntityChangeLogEvent> contactEvents = entry.getValue();
      // Initialize message for the contact
      StringBuilder messageBuilder = new StringBuilder();
      // Process each event for the contact
      for (int i = 0; i < contactEvents.size(); i++) {
        ContactDto oldDto = mapper.readValue(contactEvents.get(i).getOriginalEntity(), ContactDto.class);
        ContactDto newDto = null;
        // Deserialize original entity if available
        if (i == (contactEvents.size() - 1)) {
          Contact modifiedContact = contactRepository.findById(contactId).orElse(null);
          if (modifiedContact != null) {
            newDto = contactMapper.contactToContactDto(modifiedContact);
            // Check and map documents if available
            if (modifiedContact.getKyc() != null && modifiedContact.getKyc().getDocuments() != null) {
              for (Document doc : modifiedContact.getKyc().getDocuments()) {
                newDto.getKyc().getDocuments().add(documentMapper.documentToDocumentDto(doc));
              }
            }
          }
        } else {
          newDto = mapper.readValue(contactEvents.get(i + 1).getOriginalEntity(), ContactDto.class);
        }
        // Detect changes between old and new DTOs
        if (oldDto != null && newDto != null) {
          messageBuilder.append(contactChangeDetectorMapper.checkForContactDtoChanges(oldDto, newDto));
        }
      }
      // Notify followers with the generated message
      notifyFollowers(contactId, messageBuilder.toString());
      // Update status of processed events
      for (EntityChangeLogEvent event : contactEvents) {
        event.setStatus(EntityChangeLogStatusEnum.PROCESSED);
      }
    }
    // Save processed events
    entityChangeLogEventRepository.saveAll(events);
  }

  private void notifyFollowers(Long contactId, String message) {
    Contact contact = contactRepository.findById(contactId).orElse(null);
    List<Notification> notifications = new ArrayList<>();
    if (contact != null) {
      for (AIUser follower : contact.getFollowers()) {
        Notification notification = new Notification();
        notification.setDate(new Date());
        notification.setTitle(
            "Contact " + contact.getFirstName() + " " + contact.getLastName() + " updated");
        notification.setDescription(message);
        notification.setUser(follower);
        notification.setStatus(NotificationStatusEnum.SUCCESS);
        notifications.add(notification);
      }
    }
    notificationRepository.saveAll(notifications);
  }

}
