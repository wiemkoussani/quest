package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.deal.ActivityDealModelDTO;
import com.africinvest.erp.agentic.model.activity.ActivityModelDTO;
import com.africinvest.erp.agentic.model.investor.ActivityInvestorModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.externalEvent.ThirdPartyExternalEventMapper;
import com.africinvest.erp.converters.mappers.mission.MissionMapper;
import com.africinvest.erp.converters.mappers.services.ActivityMapperService;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.fundRaising.ActivityFundRaisingDto;
import com.africinvest.erp.dto.fundRaising.ActivityFundRaisingGridDto;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.constants.RegexConstants;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;
import java.util.stream.Collectors;

import org.jsoup.Jsoup;
import org.mapstruct.*;


@Mapper(config = GlobalMapperConfig.class, uses = {ActivityMapperService.class,
    AfricinvestEntityMapper.class, CommonMapperService.class,
    AIUserMapper.class, ParameterMapper.class, DocumentMapper.class, ContactMapper.class,
    ExternalEventMapper.class, MissionMapper.class, ThirdPartyExternalEventMapper.class})
public interface ActivityMapper {


  @Mapping(target = "introducedDate", source = "introducedDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "notes", source = "notes", qualifiedByName = "convertNotes")
  @Mapping(target = "externalParticipants", source = "extParticipants")
  @Mapping(target = "internalParticipants", source = "intParticipants")
  ActivityDto activityToActivityDto(Activity activity, @Context boolean... isFromOutlook);

  default ActivityDto activityToActivityDto(Activity activity) {
    return activityToActivityDto(activity, false);
  }

  @Mapping(target = "introducedDate",       source = "introducedDate",   qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "type",                 source = "type.value")
  @Mapping(target = "externalParticipants", source = "extParticipants",  qualifiedByName = "extContactNames")
  @Mapping(target = "internalParticipants", source = "intParticipants",  qualifiedByName = "intUserNames")
  @Mapping(target = "relatedTo",            source = "relatedTo",        qualifiedByName = "relatedToSummaryNames")
  ActivityDealModelDTO activityToActivityModelDto(Activity activity);
   List<ActivityDealModelDTO> activitiesToActivityModelDtoList(List<Activity> activities);

  @Named("extContactNames")
  default List<String> extContactNames(List<Contact> contacts) {
    if (contacts == null) return List.of();
    return contacts.stream()
            .map(c -> c.getFirstName() + " " + c.getLastName())
            .toList();
  }

  @Named("intUserNames")
  default List<String> intUserNames(List<AIUser> users) {
    if (users == null) return List.of();
    return users.stream()
            .map(u -> u.getFirstName() + " " + u.getLastName())
            .toList();
  }

  @Named("relatedToSummaryNames")
  default List<String> relatedToSummaryNames(Set<AfricinvestEntitySummary> relatedTo) {
    if (relatedTo == null) return List.of();
    return relatedTo.stream()
            .map(AfricinvestEntitySummary::getName)
            .toList();
  }

  @Named("internalParticipantsToNames")
  default List<String> internalParticipantsToNames(List<AIUserDto> participants) {
    if (participants == null) return List.of();
    return participants.stream()
            .map(u -> u.getFirstName() + " " + u.getLastName())
            .collect(Collectors.toList());
  }

  @Named("externalParticipantsToNames")
  default List<String> externalParticipantsToNames(List<ContactNameDto> participants) {
    if (participants == null) return List.of();
    return participants.stream()
            .map(c -> c.getFirstName() + " " + c.getLastName())
            .collect(Collectors.toList());
  }

  @Mapping(target = "introducedDate", source = "introducedDate", qualifiedByName = "convertTimestampToDate")
  @Mapping(source = "introducedTime", target = "introducedTime", qualifiedByName = "mapStringToDate")
  @Mapping(target = "documents", ignore = true)
  @Mapping(target = "relatedTo", ignore = true)
  Activity activityDtoToActivity(ActivityDto activityDto);


  @Mapping(target = "introducedDate", source = "introducedDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "funds", source = "relatedTo", qualifiedByName = "relatedToFundDto")
  @Mapping(target = "investors", source = "relatedTo", qualifiedByName = "relatedToInvestorDto")
  @Mapping(target = "externalParticipants", source = "extParticipants")
  @Mapping(target = "internalParticipants", source = "intParticipants")
  ActivityFundRaisingDto activityToActivityFundRaisingDto(Activity activity);

  @Mapping(target = "introducedDate", source = "introducedDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "funds", source = "relatedTo", qualifiedByName = "relatedToFundDto")
  @Mapping(target = "investors", source = "relatedTo", qualifiedByName = "relatedToInvestorDto")
  @Mapping(target = "externalParticipants", source = "extParticipants")
  @Mapping(target = "internalParticipants", source = "intParticipants")
  ActivityFundRaisingGridDto activityToActivityFundRaisingGridDto(Activity activity);


  @Mapping(target = "start", source = "introducedDate")
  @Mapping(target = "end", source = "introducedDate")
  @Mapping(target = "title", source = "activity", qualifiedByName = "constructEventTitleFromActivity")
  @Mapping(target = "type", constant = "ACTIVITY")
  EventCalendarDto activityToEventCalendarDto(Activity activity);

  @Named("constructEventTitleFromActivity")
  default String constructEventTitleFromActivity(Activity activity) {
    SimpleDateFormat formatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    formatter.setTimeZone(TimeZone.getTimeZone("Africa/Tunis"));
    StringBuilder sb = new StringBuilder();
    sb.append(activity.getType().getValue());
    sb.append('_' + formatter.format(activity.getIntroducedDate()));
    return sb.toString();
  }

  @Named("convertNotes")
  default String convertNotes(String notes, @Context boolean... isFromOutlook) {

    String notesDto = null;
    if (notes != null) {
      if (isFromOutlook != null && isFromOutlook.equals(true)) {
        org.jsoup.nodes.Document doc = Jsoup.parse(notes);
        notesDto = doc.text().replaceAll(RegexConstants.NEWLINE, "");
      } else {
        notesDto = notes;
      }
    }
    return notesDto;
  }

  @Named("mapStringToDate")
  default Date mapStringToDate(Date introducedTime) {
    return introducedTime;
  }

  @Named("formatDate")
  default String formatDate(Date date) {
    if (date == null) return null;
    return new SimpleDateFormat("yyyy-MM-dd").format(date);
  }

  @Named("contactsToNames")
  default List<String> contactsToNames(List<Contact> contacts) {
    if (contacts == null) return List.of();

    return contacts.stream()
            .map(c -> c.getFirstName() + " " + c.getLastName())
            .toList();
  }

  @Named("usersToNames")
  default List<String> usersToNames(List<AIUser> users) {
    if (users == null) return List.of();

    return users.stream()
            .map(u -> u.getFirstName() + " " + u.getLastName())
            .toList();
  }
  @Mapping(target = "introducedDate", source = "introducedDate", qualifiedByName = "formatDate")
  @Mapping(target = "notes", source = "notes")
  @Mapping(target = "externalParticipants",
          source = "extParticipants",
          qualifiedByName = "contactsToNames")

  @Mapping(target = "internalParticipants",
          source = "intParticipants",
          qualifiedByName = "usersToNames")
  public abstract ActivityModelDTO activityToActivityModelDTO(Activity activity);


  @Mapping(source = "creationDate",    target = "creationDate")
  @Mapping(source = "subject",         target = "subject")
  @Mapping(source = "notes",           target = "notes")
  @Mapping(source = "type.value",      target = "type")
  @Mapping(target = "internalParticipants", expression = "java(mapInternalParticipants(activity))")
  @Mapping(target = "externalParticipants", expression = "java(mapExternalParticipants(activity))")
  @Mapping(target = "relatedTo",            expression = "java(mapRelatedTo(activity))")
  @Mapping(target = "createdBy",            expression = "java(mapCreatedBy(activity))")
  ActivityInvestorModelDTO activityToActivityInvestorModelDTO(Activity activity);

  default List<String> mapInternalParticipants(Activity activity) {
    if (activity.getIntParticipants() == null) return List.of();
    return activity.getIntParticipants().stream()
            .map(user -> user.getFirstName() + " " + user.getLastName())
            .toList();
  }

  default List<String> mapExternalParticipants(Activity activity) {
    if (activity.getExtParticipants() == null) return List.of();
    return activity.getExtParticipants().stream()
            .map(contact -> contact.getFirstName() + " " + contact.getLastName())
            .toList();
  }

  default List<String> mapRelatedTo(Activity activity) {
    if (activity.getRelatedTo() == null) return List.of();
    return activity.getRelatedTo().stream()
            .map(AfricinvestEntitySummary::getName)
            .toList();
  }

  default String mapCreatedBy(Activity activity) {
    if (activity.getIntParticipants() != null && !activity.getIntParticipants().isEmpty()) {
      AIUser first = activity.getIntParticipants().get(0);
      return first.getFirstName() + " " + first.getLastName();
    }
    if (activity.getIntroducer() != null) {
      return activity.getIntroducer().getName();
    }
    return null;
  }


}
