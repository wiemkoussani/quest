package com.africinvest.erp.service.impl.Crm;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.activity.ActivityModelDTO;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.ActivityMapper;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.commons.Tag;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ICalItems;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.*;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.ActivityNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.TagRepository;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.mission.MissionRepository;
import com.africinvest.erp.repository.specification.ActivitySpecification;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Commons.ITagService;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import com.africinvest.erp.service.Crm.IActivityService;
import com.africinvest.erp.service.FollowUp.IFollowUpService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.impl.ExternalEvent.ExternalEventServiceFactory;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.utils.Timing;
import com.africinvest.utils.audit.AuditUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.io.File;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements IActivityService {


  private final ActivityRepository activityRepository;

  private final ContactRepository contactRepository;

  private final AIUserRepository userRepository;

  private final TagRepository tagRepository;

  private final FundRaisingRepository fundRaisingRepository;

  private final ActivityMapper activityMapper;

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  private final IMailSender mailSender;

  private final SessionBean sessionBean;

  private final ParameterMapper parameterMapper;

  private final AuditUtils auditUtils;

  private final ExternalEventServiceFactory externalEventServiceFactory;

  private final DocumentMapper documentMapper;

  private final AfricinvestEntityMapper africinvestEntityMapper;

  private final InvestorRepository investorRepository;

  private final IAccessRightsDefaultService accessRightsDefaultService;

  private final IComplianceRuleService ruleService;

  private final MissionRepository missionRepository;

  private final IAccessRightsSpecificationService accessRightsSpecificationService;

  private final MailTemplateRepository mailTemplateRepository;

  private final IMailingMergeTagsService mergeTagsService;

  private final IFollowUpService followUpService;

  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;

  private final IDocumentService documentService;

  private final ITagService tagService;


  @Override
  public ActivityDto saveActivity(ActivityDto activity) {
    auditUtils.activateAudit(activity.getRelatedTo(), activity.getExternalParticipants(), activity.getFundRaising());
    Activity activityDom = null;
    Activity retrivedActivity = null;

    if (activity.getExternalEvent() != null) {
      this.setActivityExternalEventAccurentTime(activity);

      try {
        if (activity.getTypeRelatedLink() != null) {
          activity.getExternalEvent().setOnlineMeetingURL(activity.getTypeRelatedLink());
        }
        if (activity.getExternalEvent().getId() == null) {
          activity.setExternalEvent(
              externalEventServiceFactory.getService(activity.getExternalEvent().getEventAPIProvider())
                  .createEventWithoutLink(activity.getExternalEvent()));
        } else {
          externalEventServiceFactory.getService(activity.getExternalEvent().getEventAPIProvider())
              .updateEvent(activity.getExternalEvent());
        }
      } catch (IOException | GeneralSecurityException e) {
        throw new RuntimeException(e);
      }
    }

    if (activity.getId() != null && activity.getId() != 0) {
      retrivedActivity = activityRepository.findById(activity.getId()).orElse(null);
      activityDom = activityMapper.activityDtoToActivity((activity));
      activityDom.setCreationDate(retrivedActivity.getCreationDate());
    } else {
      activityDom = activityMapper.activityDtoToActivity((activity));// activity.toActivity();
      activityDom.setCreationDate(new Date());
    }
    activityDom = activityRepository.save(activityDom);
    setActivityRelatedTo(activity, activityDom);

    setActivityExternalParticipants(activity, activityDom);

    setActivityInternalParticipants(activity, activityDom);

    setActivityDocuments(activity, activityDom);

    setActivityMission(activity, activityDom);

    Activity savedActivity = activityRepository.save(activityDom);

    // TODO add activity to external participants
    /**
     * List<Contact> externalParticipants = savedActivity.getExtParticipants();
     * Contact cont; for (int i = 0; i < externalParticipants.size(); i++) { cont =
     * externalParticipants.get(i); cont.getActivities().add(savedActivity); } //
     * contactRepository.save(externalParticipants);
     **/
    if (activity.isSendInvitation()) {
      sendMailToUsersContact(activity, sessionBean.getUser());
    }
    ActivityDto dto = activityMapper.activityToActivityDto(savedActivity, false);
    Set<OwnedEntity> ownedEntities = new HashSet<>();
    ownedEntities.add(savedActivity);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getPrivilegeLevelMap(ownedEntities, AccessRightsModuleEnum.ACTIVITY);
    dto.setPermissionLevel(privilegeMap.getOrDefault(savedActivity.getId(), PrivilegeLevelsConstants.NO_ACCESS));
    accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.ACTIVITY, savedActivity.getId());
    return dto;
  }

  public void setActivityMission(ActivityDto activity, Activity activityDom) {
    if (activity.getMissionId() != null) {
      activityDom.setMission(missionRepository.findById(activity.getMissionId()).orElse(null));
    }
  }

  public void setActivityDocuments(ActivityDto activity, Activity activityDom) {
    activityDom.getDocuments().clear();
    if (activity.getDocuments() != null) {
      List<Document> documents = new ArrayList<>();
      Document document;
      for (DocumentDto documentDto : activity.getDocuments()) {
        document = documentMapper.documentDtoToDocument(documentDto);
        documentService.removeStagingTagFromDocument(document);
        documents.add(document);
      }
      activityDom.getDocuments().addAll(documents);

    }
  }

  public void setActivityInternalParticipants(ActivityDto activity, Activity activityDom) {
    activityDom.getIntParticipants().clear();
    if (!activity.getInternalParticipants().isEmpty()) {
      List<AIUser> intParticipantsList = new ArrayList<>();
      for (AIUserDto aiUserDto : activity.getInternalParticipants()) {
        AIUser user = new AIUser();
        user.setId(aiUserDto.getId());
        intParticipantsList.add(user);
      }
      activityDom.getIntParticipants().addAll(intParticipantsList);
    }
  }

  public void setActivityExternalParticipants(ActivityDto activity, Activity activityDom) {
    activityDom.getExtParticipants().clear();
    if (!activity.getExternalParticipants().isEmpty()) {
      List<Contact> extParticipantsList = new ArrayList<>();
      for (ContactNameDto contactDto : activity.getExternalParticipants()) {
        Contact contact = new Contact();
        contact.setId(contactDto.getId());
        extParticipantsList.add(contact);
      }
      activityDom.getExtParticipants().addAll(extParticipantsList);
    }
  }

  public void setActivityRelatedTo(ActivityDto activity, Activity activityDom) {
    activityDom.getRelatedTo().clear();
    if (activity.getRelatedTo() != null) {
      Set<AfricinvestEntitySummary> relatedToList = new HashSet<>();
      List<Tag> tagList = new ArrayList<>();
      for (AfricinvestEntityDto africinvestEntityDto : activity.getRelatedTo()) {
        if (africinvestEntityDto.getType() != null && africinvestEntityDto.getType().equals(AfricinvestEntityEnumType.FUNDRAISING)) {
          FundRaising fundRaising = fundRaisingRepository.findById(africinvestEntityDto.getId()).orElse(null);
          AfricinvestEntitySummary fundEntity = fundRaising.getFundName().getSummary();
          AfricinvestEntitySummary investorEntity = fundRaising.getInvestor().getSummary();
          relatedToList.add(fundEntity);
          relatedToList.add(investorEntity);
        }
        if (africinvestEntityDto.getId() == null || africinvestEntityDto.getId() == 0) {
          tagList.add(new Tag(africinvestEntityDto.getName()));
        } else {
          relatedToList.add(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntitySummary(africinvestEntityDto));
        }
      }
      relatedToList.addAll(tagService.saveTags(tagList));
      activityDom.setRelatedTo(relatedToList);
    }
  }

  public void setActivityExternalEventAccurentTime(ActivityDto activity) {
    Date datePart = new Date(activity.getIntroducedDate());
    Date timePart = activity.getIntroducedTime() != null ? activity.getIntroducedTime() : null;

    Calendar timeCalendar = Calendar.getInstance();
    timeCalendar.setTime(timePart);

    Calendar combinedCalendar = Calendar.getInstance();
    combinedCalendar.setTime(datePart);

    combinedCalendar.set(Calendar.HOUR_OF_DAY, timeCalendar.get(Calendar.HOUR_OF_DAY));
    combinedCalendar.set(Calendar.MINUTE, timeCalendar.get(Calendar.MINUTE));
    combinedCalendar.set(Calendar.SECOND, timeCalendar.get(Calendar.SECOND));
    combinedCalendar.set(Calendar.MILLISECOND, 0);
    String formattedDate = formatEventDate(combinedCalendar.getTime());

    activity.getExternalEvent().setStartDateTime(formattedDate);
    activity.getExternalEvent().setEndDateTime(formattedDate);
  }

  public String formatEventDate(Date introducedDate) {
    ZonedDateTime zonedDateTime = introducedDate.toInstant()
        .atZone(ZoneId.of("Africa/Tunis"));

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateFormatConstants.ISO_LOCAL);
    return zonedDateTime.format(formatter);
  }

  @Override
  @Transactional
  public ActivityDto getActivity(Long id) throws ActivityNotFoundException {
    Activity activity = activityRepository.findById(id).orElse(null);
    if (activity == null) {
      throw new ActivityNotFoundException();
    }
    return activityMapper.activityToActivityDto(activity, false);
  }

  @Override
  @Transactional
  public List<Activity> getRawActivities(ActivityFilterDto filter) {
    Specification<Activity> specification = Specification.where(
            new EntitySpecification<>(getActivitySpecification(filter, "", null, null),
                    new SpecificationConfig("id", "DESC", "", "")));
    specification = specification.and(
            accessRightsSpecificationService.getActivityAccessRightsSpecification(true));
    return activityRepository.findAll(specification, PageRequest.of(0, 200)).getContent();
  }

  @Override
  @Transactional
  public ActivityDto getActivity(Long activityId, Integer revisionNumber) throws ActivityNotFoundException {
    Activity activity = findActivityFromRepository(activityId, revisionNumber);
    if (activity == null) {
      throw new ActivityNotFoundException();
    }
    return activityMapper.activityToActivityDto(activity, false);
  }

  public Activity findActivityFromRepository(Long activityId, Integer revisionNumber) {
    Activity activity;
    if (revisionNumber == null) {
      activity = activityRepository.findById(activityId).orElse(null);
    } else {
      activity = activityRepository.findRevision(activityId, revisionNumber).get().getEntity();
    }
    return activity;
  }

  @Override
  @Transactional
  public ResultListWrapper<ActivityDto> getActivityPage(ActivityFilterDto filter, PageRequest pageRequest,
      SpecificationConfig specificationConfig, String displayActivitiesParam, Long companyId, Long fundId, Long ruleId,
      Boolean applyAccessRights) {
    specificationConfig.setSearchFields(
        Arrays.asList("notes", "subject", "type.value", "introducedDate", "introducer.name", "extParticipants.lastName",
            "extParticipants.firstName", "intParticipants.firstName", "intParticipants.lastName"));
    Specification<Activity> specification = Specification.where(
        new EntitySpecification<>(getActivitySpecification(filter, displayActivitiesParam, companyId, fundId), specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getActivityAccessRightsSpecification(true));
    List<Activity> activities;
    Long count = 0L;
    if (ruleId == -1) {
      Page<Activity> activitiesPage = activityRepository.findAll(specification, pageRequest);
      activities = activitiesPage.getContent();
      count = activitiesPage.getTotalElements();
    } else {
      ResultListWrapper<Activity> activitiesCollections = ruleService.applyRulePageByIdWithConvertion(ruleId, pageRequest,
          applyAccessRights);
      activities = new ArrayList<>(activitiesCollections.getResults());
      count = activitiesCollections.getCount();
    }
    List<ActivityDto> activitiesDto = getActivitiesDtoAndSetPermissionLevel(activities);

    return new ResultListWrapper<>(count, activitiesDto);
  }

  @Override
  public List<ActivityModelDTO> getActivityForModel(ActivityFilterDto filter, String displayActivitiesParam, Long companyId, Long fundId){
    if (filter == null){
      filter = new ActivityFilterDto();
    }
    SpecificationConfig specificationConfig = new SpecificationConfig("id","Desc");

    Specification<Activity> specification = Specification.where(
            new EntitySpecification<>(getActivitySpecification(filter, displayActivitiesParam, companyId, fundId), specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getActivityAccessRightsSpecification(true));
    List<Activity> activities = activityRepository.findAll(specification);

    return activities.stream().map(activityMapper::activityToActivityModelDTO).toList();
  }

  public List<ActivityDto> getActivitiesDtoAndSetPermissionLevel(List<Activity> activities) {
    List<ActivityDto> activitiesDto = new ArrayList<>();
    Set<OwnedEntity> ownedEntities = new HashSet<>();
    ownedEntities.addAll(activities);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getPrivilegeLevelMap(ownedEntities, AccessRightsModuleEnum.ACTIVITY);

    for (Activity activity : activities) {
      ActivityDto dto = activityMapper.activityToActivityDto(activity, false);
      dto.setPermissionLevel(privilegeMap.getOrDefault(activity.getId(), PrivilegeLevelsConstants.NO_ACCESS));
      activitiesDto.add(dto);
    }
    return activitiesDto;
  }


  public ActivitySpecification getActivitySpecification(ActivityFilterDto filter, String displayActivitiesParam, Long companyId,
      Long fundId) {
    Timing.init();
    List<Parameter> types = new ArrayList<>();
    List<Long> investorEntitiesIds = new ArrayList<>();

    for (ParameterDto param : filter.getType()) {
      types.add(parameterMapper.parameterDtoToParameter(param));
    }
    List<Long> relatedTo = new ArrayList<>();
    for (AfricinvestEntityDto elt : filter.getRelatedTo()) {
      relatedTo.add(elt.getId());
      if (elt.getCategory() != null && elt.getCategory().equals(AfricinvestEntityCategoryEnum.INVESTOR)) {
        investorEntitiesIds.add(elt.getId());
      }
    }
    relatedTo.addAll(
        investorRepository.getInvestorsByRelatedEntitiesIds(investorEntitiesIds).stream().map(AfricinvestEntitySummary::getId).collect(
            Collectors.toSet()));
    if (fundId != null) {
      relatedTo.add(fundId);
    }
    if (companyId != null) {
      relatedTo.add(companyId);
    }
    return new ActivitySpecification(displayActivitiesParam, filter.getStartDate(), filter.getEndDate(), types,
        relatedTo, new HashSet<>());
  }


  @Override
  public void deleteActivity(Long id) {
    //Audit Related
    Activity activity = activityRepository.findById(id).get();
    List<AfricinvestEntityDto> africinvestEntityDtos = new ArrayList<>();
    Set<AfricinvestEntitySummary> africinvestEntities = activity.getRelatedTo();
    for (AfricinvestEntitySummary africinvestEntitySummary : africinvestEntities) {
      africinvestEntityDtos.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(africinvestEntitySummary));
    }
    auditUtils.activateAudit(africinvestEntityDtos, null, activity.getFundRaising());
    //end audit
    followUpService.deleteFollowUpByActivityId(id);
    activityRepository.deleteById(id);

  }

  @Override
  @Transactional
  public ResultListWrapper<ActivityDto> getInvestorActivities(Long investorId, int page, int itemPerPage) {
    String displayActivityParam = "";
    SpecificationConfig specificationConfig = new SpecificationConfig();
    Specification<Activity> specification = Specification.where(
        new EntitySpecification<Activity>(getInvestorActivitySpecification(displayActivityParam, investorId), specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getActivityAccessRightsSpecification(false));
    List<Activity> activities = activityRepository.findAll(specification, PageRequest.of(page - 1, itemPerPage)).getContent();
    List<ActivityDto> activitiesDtoList = new ArrayList<>();

    Set<OwnedEntity> ownedEntities = new HashSet<>();
    ownedEntities.addAll(activities);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getPrivilegeLevelMap(ownedEntities, AccessRightsModuleEnum.ACTIVITY);

    for (Activity activity : activities) {
      ActivityDto dto = activityMapper.activityToActivityDto(activity, false);
      dto.setPermissionLevel(privilegeMap.get(activity.getId()));
      activitiesDtoList.add(dto);
    }
    Long count = activityRepository.countInvestorActivities(investorId);
    return new ResultListWrapper<>(count, activitiesDtoList);
  }

  public ActivitySpecification getInvestorActivitySpecification(String displayActivitiesParam, Long investorId) {
    List<Parameter> types = new ArrayList<>();
    Set<Long> relatedOrExtParticipantsIds = new HashSet<>();
    Investor investor = investorRepository.findById(investorId).orElse(null);
    if (investor != null && !(investor instanceof InvestorVehicle)) {
      relatedOrExtParticipantsIds.add(investor.getInvestorEntity().getId());
    }
    relatedOrExtParticipantsIds.add(investorId);
    return new ActivitySpecification(displayActivitiesParam, null, null, types, new ArrayList<>(), relatedOrExtParticipantsIds);

  }

  public void sendMailToUsersContact(ActivityDto activity, AIUser organizer) {

    String subject = activity.getType().getValue();
    List<ContactNameDto> contacts = activity.getExternalParticipants();
    List<AIUserDto> users = activity.getInternalParticipants();
    List<String> contactsEmails = new ArrayList<>();
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.ACTIVITY_MEETING);
    for (ContactNameDto contact : contacts) {
      Contact contactDom = contactRepository.findById(contact.getId()).orElse(null);
      for (ContactInfo contactInfo : contactDom.getInfo()) {
        if (contactInfo.getInfoType().equals(ContactInfoEnum.EMAIL) && contactInfo.isMain()) {
          contactsEmails.add(contactInfo.getValue());
          break;
        }
      }

    }
    for (AIUserDto userDto : users) {
      AIUser user = userRepository.findById(userDto.getId()).orElse(null);
      if (user.getEmail() != null) {
        contactsEmails.add(user.getEmail());
      }
    }
    if (!contactsEmails.isEmpty()) {
      String mailBody = template.getHtmlData();
      String mailBodyWithMergeTags = this.mergeTagsService.addMergeTags(mailBody, activity);
      Mail mail = new Mail();
      mail.setContentType("text/calendar;application/ics; charset=\"utf-8\"; method=REQUEST");
      mail.setMailSubject(subject);
      mail.setMailContent(mailBodyWithMergeTags);
      ICalItems item = new ICalItems();
      if (activity.getIntroducedDate() != null) {
        item.setStartDate(new Date(activity.getIntroducedDate()));
      }
      if (organizer != null) {
        item.setOrganizer(organizer.getEmail());
      } else if (activity.getInvitationSender() != null) {
        item.setOrganizer(activity.getInvitationSender());
      }
      item.setSubject(subject);
      item.setDescription(mailBodyWithMergeTags);
      item.setAttendees(contactsEmails);
      File file = mailSender.constructICalFile(item);
      mail.setAttachementFile(file);
      mailSender.sendMailFromClassToMany(contactsEmails.toArray(new String[contactsEmails.size()]), mail, this.getClass().getSimpleName());
    }
  }


}
