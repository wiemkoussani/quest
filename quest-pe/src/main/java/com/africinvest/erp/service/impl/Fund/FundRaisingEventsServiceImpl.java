package com.africinvest.erp.service.impl.Fund;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.event.EventModelDTO;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.FundRaisingMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Event;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ICalItems;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.fundRaising.EventDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.FundRaisingNotFoundException;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsEventSpecification;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.fund.EventReposiroty;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.specification.EventSpecification;
import com.africinvest.erp.service.Fund.IFundRaisingEventsService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.io.File;
import java.util.*;
import java.util.stream.StreamSupport;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundRaisingEventsServiceImpl implements IFundRaisingEventsService {


  private final FundRaisingMapper fundRaisingMapper;
  private final EventReposiroty eventRepo;
  private final ContactRepository contactRepository;
  private final IMailSender mailSender;
  private final SessionBean sessionBean;
  private final DocumentMapper documentMapper;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;
  private final IDocumentService documentService;
  private final FundRepository fundRepository;

  @Override
  @Transactional
  public ResultListWrapper<EventDto> getFundRaisingEventPage(PageRequest pageRequest,
      String displayEventParam,
      Long fundId,
      SpecificationConfig specificationConfig) {

    Specification<Event> specification =
        getEventSpecification(displayEventParam, fundId, specificationConfig);
    List<Event> events = findEventWithPage(pageRequest, specification);
    List<EventDto> eventsDto = convertEventToEventDto(events);
    Long count = eventRepo.count(specification);
    return new ResultListWrapper<>(count, eventsDto);
  }

  @Override
  public List<EventModelDTO> getFundRaisingEventForModel(@NotNull Long fundId,@NotNull String displayEventParam) {

    List<String> allowed = List.of("all", "upComing", "previous");

    if (!allowed.contains(displayEventParam)) {
      displayEventParam = "all";
    }
    PageRequest pageRequest = PageRequest.of(0, Integer.MAX_VALUE);
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC");
    Specification<Event> specification =
            getEventSpecification(displayEventParam, fundId, specificationConfig);
    List<Event> events = findEventWithPage(pageRequest, specification);
    return events.stream().map(fundRaisingMapper::eventToEventModelDTO).toList();

  }

  @Override
  public List<EventDto> getFundRaisingEvents(
      String displayEventParam, SpecificationConfig specificationConfig) {

    Specification<Event> specification =
        getEventSpecification(displayEventParam, null, specificationConfig);
    List<Event> events = eventRepo.findAll(specification);
    return convertEventToEventDto(events);
  }

  private List<EventDto> convertEventToEventDto(List<Event> events) {
    Set<OwnedEntity> ownedEntities = new HashSet<>();
    for (Event event : events) {
      ownedEntities.addAll(event.getFunds());
    }
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(ownedEntities,
        AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES);
    List<EventDto> eventsDto = new ArrayList<>();
    for (Event event : events) {
      EventDto eventDto = fundRaisingMapper.eventToEventDto(event);
      eventDto.setPermissionLevel(getPermissionLevel(privilegeMap, event));
      eventsDto.add(eventDto);
    }
    return eventsDto;
  }

  private List<Event> findEventWithPage(
      PageRequest pageRequest, Specification<Event> specification) {
    List<Event> events = eventRepo.findAll(specification, pageRequest).getContent();
    return events;
  }

  private Specification<Event> getEventSpecification(
      String displayEventParam, Long fundId, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList("eventName", "endDate", "startDate", "eventType.value",
            "users.login", "funds.shortName", "targetInvestors.summary.name",
            "eventLocations.name"));
    Specification<Event> specification = new EntitySpecification<Event>(new EventSpecification(displayEventParam, fundId),
        specificationConfig);
    AccessRightsEventSpecification accessRightsSpecification = accessRightsSpecificationService.getEventSpecification();
    specification = specification.and(accessRightsSpecification);
    return specification;
  }

  private Long getPermissionLevel(Map<Long, Long> privilegeMap, Event event) {
    Long permissionLevel = PrivilegeLevelsConstants.NO_ACCESS;
    if (event.getFunds().isEmpty()) {
      return PrivilegeLevelsConstants.FULL_ACCESS;
    }
    for (Fund fund : event.getFunds()) {
      permissionLevel = Math.max(permissionLevel, privilegeMap.getOrDefault(fund.getId(), PrivilegeLevelsConstants.NO_ACCESS));
    }
    return permissionLevel;
  }


  @Override
  public EventDto saveEvent(EventDto event) {
    Event eventDom = fundRaisingMapper.eventDtoToEvent(event);
    eventDom = eventRepo.save(eventDom);
    eventDom.getDocuments().clear();
    if (event.getDocuments() != null) {
      List<Document> documents = new ArrayList<>();
      Document document;
      for (DocumentDto documentDto : event.getDocuments()) {
        document = documentMapper.documentDtoToDocument(documentDto);
        documentService.removeStagingTagFromDocument(document);
        documents.add(document);
      }
      eventDom.getDocuments().addAll(documents);

    }
    eventDom = eventRepo.save(eventDom);
    sendMailToInvestorsContact(eventDom, sessionBean.getUser());
    return fundRaisingMapper.eventToEventDto(eventDom);
  }

  public void sendMailToInvestorsContact(Event event, AIUser organizer) {
    if (event.getTargetInvestors() != null && event.getTargetInvestors().size() > 0) {
      String subject = "Fund Raising Event: " + event.getEventName();
      List<AfricinvestEntity> contacts = event.getTargetInvestors();
      List<String> contactsEmails = new ArrayList<String>();
      for (AfricinvestEntity contact : contacts) {
        if (contact.getEntityType() != null
            && contact.getEntityType().equals(AfricinvestEntityEnumType.CONTACT)) {
          Contact contactDom = contactRepository.findById(contact.getId()).orElse(null);
          for (ContactInfo contactInfo : contactDom.getInfo()) {
            if (contactInfo.getInfoType().equals(ContactInfoEnum.EMAIL) && contactInfo.isMain()) {
              contactsEmails.add(contactInfo.getValue());
              break;
            }
          }

        }
      }
      if (contactsEmails.size() > 0) {
        MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
            MailTemplateRelatedEventEnum.FUNDRAISING_EVENT);
        String mailBody = template.getHtmlData();
        String mailBodyWithMergeTags = this.mergeTagsService.addMergeTags(mailBody, event);
        Mail mail = new Mail();
        mail.setContentType("text/calendar; charset=\"utf-8\"; method=REQUEST");

        mail.setMailSubject(subject);
        mail.setMailContent(mailBodyWithMergeTags);
        ICalItems item = new ICalItems();
        if (event.getStartDate() != null) {
          item.setStartDate(new Date(event.getStartDate().getTime()));
        }
        if (event.getEndDate() != null) {
          item.setEndDate(new Date(event.getEndDate().getTime()));
        }
        String locations = "";
        if (event.getEventLocations() != null && event.getEventLocations().size() > 0) {
          for (Location location : event.getEventLocations()) {
            locations += location.getGenericName() + ", ";
          }
        } else {
          locations = "-";
        }
        item.setOrganizer(organizer.getEmail());
        item.setLocation(locations);
        item.setSubject(subject);
        item.setDescription(mailBodyWithMergeTags);
        File file = mailSender.constructICalFile(item);
        mail.setAttachementFile(file);
        mailSender.sendMailFromClassToMany(contactsEmails.toArray(new String[contactsEmails.size()]), mail,
            this.getClass().getSimpleName());
      }
    }
  }

  @Override
  @Transactional
  public ResultListWrapper<EventDto> getEvents(int page, int itemPerPage) {
    int pageSize = itemPerPage;
    List<Event> events = eventRepo.findAll(PageRequest.of(page - 1, pageSize)).getContent();
    List<EventDto> eventsDto = convertEventToEventDto(events);
    Long count = eventRepo.count();
    return new ResultListWrapper<>(count, eventsDto);
  }

  @Override
  @Transactional
  public List<EventCalendarDto> getEventsBetweenDates(Date startDate, Date endDate) {
    List<Event> events = eventRepo.findBetweenDates(startDate, endDate);
    List<EventCalendarDto> eventsDto = new ArrayList<>();
    for (Event event : events) {
      eventsDto.add(fundRaisingMapper.eventToEventCalendarDto(event));
    }
    return eventsDto;
  }

  @Override
  public void deleteEvent(Long id) {
    eventRepo.deleteById(id);

  }

  @Override
  @Transactional
  public EventDto getEvent(Long eventId, Integer revisionNumber)
      throws FundRaisingNotFoundException {
    Event event = findEventFromRepository(eventId, revisionNumber);
    if (event == null) {
      throw new FundRaisingNotFoundException();
    }
    return fundRaisingMapper.eventToEventDto(event);

  }

  private Event findEventFromRepository(Long eventId, Integer revisionNumber) {
    Event event;
    if (revisionNumber == null) {
      event = eventRepo.findById(eventId).orElse(null);
    } else {
      event = eventRepo.findRevision(eventId, revisionNumber).get().getEntity();
    }
    return event;
  }

  @Override
  @Transactional
  public List<EventDto> getEventsByFundName(String fundName) {
    // Find funds matching the name or short name
    List<Fund> funds = fundRepository.findByWordSearch(fundName);
    
    if (funds.isEmpty()) {
      return new ArrayList<>();
    }
    
    // Collect all events associated with the found funds
    Set<Event> allEventsSet = new HashSet<>();
    List<Event> allEvents = StreamSupport.stream(eventRepo.findAll().spliterator(), false)
        .toList();
    
    for (Fund fund : funds) {
      for (Event event : allEvents) {
        if (event.getFunds() != null && event.getFunds().contains(fund)) {
          allEventsSet.add(event);
        }
      }
    }
    
    // Convert to list and then to DTOs
    return convertEventToEventDto(new ArrayList<>(allEventsSet));
  }

  @Override
  @Transactional
  public List<EventCalendarDto> getEventsByFundNameWithDateFilter(
      String fundName, String filterType, Date startDate, Date endDate) {
    // Find funds matching the name
    List<Fund> funds = fundRepository.findByWordSearch(fundName);
    
    if (funds.isEmpty()) {
      return new ArrayList<>();
    }
    
    Date now = new Date();
    Set<EventCalendarDto> resultEventsSet = new HashSet<>();
    List<Event> allEvents = StreamSupport.stream(eventRepo.findAll().spliterator(), false)
        .toList();
    
    // Collect events matching the fund and date filter
    for (Fund fund : funds) {
      for (Event event : allEvents) {
        if (event.getFunds() != null && event.getFunds().contains(fund)) {
          boolean includeEvent = false;
          
          if ("upcoming".equalsIgnoreCase(filterType)) {
            // Events that start from now onwards
            if (event.getStartDate() != null && event.getStartDate().getTime() >= now.getTime()) {
              includeEvent = true;
            }
          } else if ("past".equalsIgnoreCase(filterType)) {
            // Events that have already ended
            if (event.getEndDate() != null && event.getEndDate().getTime() <= now.getTime()) {
              includeEvent = true;
            }
          } else if ("between".equalsIgnoreCase(filterType) && startDate != null && endDate != null) {
            // Events between specified dates
            if (event.getStartDate() != null && event.getEndDate() != null) {
              if (event.getStartDate().getTime() >= startDate.getTime() && 
                  event.getEndDate().getTime() <= endDate.getTime()) {
                includeEvent = true;
              }
            }
          } else if ("all".equalsIgnoreCase(filterType)) {
            // All events for the fund
            includeEvent = true;
          }
          
          if (includeEvent) {
            EventCalendarDto dto = fundRaisingMapper.eventToEventCalendarDto(event);
            resultEventsSet.add(dto);
          }
        }
      }
    }
    
    return new ArrayList<>(resultEventsSet);
  }
}
