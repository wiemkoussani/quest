package com.africinvest.erp.converters.mappers.followUp;

import com.africinvest.erp.agentic.model.deal.FollowUpSummaryModelDTO;
import com.africinvest.erp.agentic.model.investor.FollowUpModelDTO;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.followUp.FollowUp;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.followUp.FollowUpDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Mapper(config = GlobalMapperConfig.class, uses = {ActivityMapper.class, AIUserMapper.class, AfricinvestEntityMapper.class,
    ParameterMapper.class, DocumentMapper.class})
public interface FollowUpMapper {


  FollowUp followUpDtoToFollowUp(FollowUpDto followUpDto);

  FollowUpDto followUpToFollowUpDto(FollowUp followUp);
  @Mapping(target = "id", ignore = true)
  FollowUpDto followUpDtoToFollowUpDtoNoId(FollowUpDto followUpDto);

  List<FollowUpDto> followUpDtoListToFollowUpDtoNoIdList(List<FollowUpDto> followUpDtoList);

  @Named("dateToString")
  default String dateToString(Date value) {
    if (value == null) return null;
    return new java.sql.Timestamp(value.getTime())
            .toLocalDateTime()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
  }
  @Mapping(target = "dueDate", source = "dueDate", qualifiedByName = "dateToString")
  @Mapping(target = "status", source = "status.synonym")
  public abstract com.africinvest.erp.agentic.model.followUp.FollowUpModelDTO followUpToFollowUpModelDTO(FollowUp followUp);



  @Mapping(target = "statusValue",        source = "status.synonym")
  @Mapping(target = "activitySubject",    source = "activity.subject")
  @Mapping(target = "activityType",       source = "activity.type.value")
  @Mapping(target = "relatedToNames",     expression = "java(toNames(followUp.getRelatedTo()))")
  @Mapping(target = "responsibleNames",   expression = "java(toUserNames(followUp.getResponsibles()))")
  @Mapping(target = "documentNames",      expression = "java(toDocNames(followUp.getDocuments()))")
  FollowUpSummaryModelDTO FollowUpToFollowUpSummaryModelDto(FollowUp followUp);

  List<FollowUpSummaryModelDTO> FollowUpListToFollowUpSummaryModelListDto(List<FollowUp> followUps);

  default List<String> toNames(Set<AfricinvestEntitySummary> entities) {
    if (entities == null) return List.of();
    return entities.stream()
            .map(AfricinvestEntitySummary::getName)
            .filter(Objects::nonNull)
            .toList();
  }

  default List<String> toUserNames(Set<AIUser> users) {
    if (users == null) return List.of();
    return users.stream()
            .map(u -> u.getFirstName() + " " + u.getLastName())
            .toList();
  }

  default List<String> toDocNames(List<Document> docs) {
    if (docs == null) return List.of();
    return docs.stream()
            .map(Document::getName)
            .filter(Objects::nonNull)
            .toList();
  }
}
