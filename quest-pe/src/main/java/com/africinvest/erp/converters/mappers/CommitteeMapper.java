package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.deal.CommitteeMeetingModelDTO;
import com.africinvest.erp.agentic.model.committee.CommitteeMeetingDetailsModelDTO;
import com.africinvest.erp.agentic.model.committee.CommitteeMeetingMiniModelDTO;
import com.africinvest.erp.agentic.model.signature.DealSignatureAndApprovalModelDTO;
import com.africinvest.erp.agentic.model.signature.SignatureModelDTO;
import com.africinvest.erp.agentic.model.presenceForm.PresenceFormModelDTO;
import com.africinvest.erp.agentic.model.followUp.ActionFollowUpModelDTO;
import com.africinvest.erp.agentic.model.followUp.CommitteeFollowUpModelDTO;
import com.africinvest.erp.agentic.model.followUp.ConditionFollowUpModelDTO;
import com.africinvest.erp.agentic.model.user.CommitteeParticipantModelDTO;
import com.africinvest.erp.agentic.model.presenceForm.PresenceFormTopicModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.committee.*;
import com.africinvest.erp.domain.company.CommitteeDecisionParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.committee.*;
import com.africinvest.erp.dto.crm.CommitteeDecisionParameterDto;
import com.africinvest.erp.dto.deal.DealNameDto;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, LocationMapper.class,
    AIUserMapper.class,
    CompanyMapper.class,
    DealMapper.class, ParameterMapper.class, DealOverviewMapper.class,
    DealSnapshotMapper.class, AfricinvestEntityMapper.class,
    DocumentMapper.class})

public abstract class CommitteeMapper {

  @Autowired
  private DealOverviewMapper dealOverviewMapper;

  @Mapping(target = "executiveCommitteeTitle", source = "exCommitteeTitle")
  @Mapping(target = "user", source = "user.id", qualifiedByName = "getAIUserById")
  public abstract CommitteeUserMembership committeeUserMembershipDtoToCommitteeUserMembership(
      CommitteeUserMembershipDto dto);


  @Mapping(target = "membershipId", source = "membership.id")
  @Mapping(target = "exCommitteeTitle", source = "executiveCommitteeTitle")
  @Mapping(target = "committeeType", source = "membership.committeeMemberType")
  @Mapping(target = "user", source = "user", qualifiedByName = "aiUserToSimpleAIUserDto")
  public abstract CommitteeUserMembershipDto committeeUserMembershipToCommitteeUserMembershipDto(
      CommitteeUserMembership member);


  public abstract CommitteeMembershipDto committeeMembershipToCommitteeMembershipDto(
      CommitteeMembership member);


  @Mapping(target = "committeeMemberType", source = "committeeType")
  @Mapping(target = "documents", ignore = true)
  public abstract CommitteeMeeting committeeMeetingDtoToCommitteeMeeting(
      CommitteeMeetingDto committeeMeetingDto);


  @Mapping(target = "committeeMemberType", source = "committeeType")
  @Mapping(target = "committeeParticipants", ignore = true)
  public abstract CommitteeMeeting committeeDetailDtoToCommitteeMeeting(
      CommitteeDetailDto committeeDetailDto);

  @Named("dealNameDtoListToStringList")
  public List<String> dealNameDtoListToStringList(List<DealNameDto> deals) {
    if (deals == null) return List.of();
    return deals.stream().map(DealNameDto::getDealName).collect(Collectors.toList());
  }

  @Mapping(target = "committeeType", source = "committeeMemberType")
  @Mapping(target = "deals", source = "topics")
  @Mapping(target = "documents", ignore = true)
  public abstract CommitteeMeetingDto committeeMeetingToCommitteeMeetingDto(CommitteeMeeting committee);

  @Mapping(target = "deals", source = "topics")
  @Mapping(target = "committeeType", source = "committeeMemberType")
  public abstract CommitteeMeetingGridDto committeeMeetingToCommitteeMeetingGridDto(CommitteeMeeting committee);

  @Mapping(target = "committeeType", source = "committeeMemberType")
  public abstract CommitteeMeetingCashflowDto committeeMeetingToCommitteeMeetingCashflowDto(CommitteeMeeting committee);

  public List<DealNameDto> committeeTopicToDealNameDtos(Set<CommitteeTopic> topics) {
    List<DealNameDto> dealNameDtoList = new ArrayList<>();
    if (topics != null) {
      topics.forEach(committeeTopic -> dealNameDtoList.add(dealOverviewMapper.dealToDealNameDto(committeeTopic.getDeal())));
    }
    return dealNameDtoList;
  }

  @Mapping(target = "committeeType", source = "committeeMemberType")
  public abstract CommitteeTopicGridDto committeeMeetingToCommitteeTopicGridDto(CommitteeMeeting committee);


  @Mapping(target = "committeeType", source = "committeeMemberType")
  @Mapping(target = "committeeTopics", source = "topics")
  public abstract CommitteeDetailDto committeeMeetingToCommitteeDetailDto(CommitteeMeeting committee);


  @Mapping(target = "relatedTo", source = "relatedTo.id", qualifiedByName = "getCompanyById")
  @Mapping(target = "actionsFollowUp", ignore = true)
  @Mapping(target = "deal", ignore = true)
  @Mapping(target = "conditionsFollowUp", ignore = true)
  public abstract CommitteeTopic committeeTopicDtoToCommitteeTopic(CommitteeTopicDto dto);


  public abstract CommitteeTopicDto committeeTopicToCommitteeTopicDto(CommitteeTopic topic);


  @Mapping(target = "committeeType", source = "committeeMemberType")
  public abstract CommitteeSummaryDto committeeMeetingToCommitteeSummaryDto(CommitteeMeeting committee);


  @Mapping(target = "mainReason", source = "mainReasons")
  @Mapping(target = "committeTopic", source = "committeeTopic")
  public abstract CommitteeFollowUp committeeFollowUpDtoToCommitteeFollowUp(CommitteeFollowUpDto dto);


  @Mapping(target = "mainReasons", source = "mainReason")
  @Mapping(target = "committeeTopic", source = "committeTopic")
  @Mapping(target = "committeeId", source = "committee.id")
  @Mapping(target = "date", source = "committee.date")
  @Mapping(target = "committeeType", source = "committee.committeeMemberType")
  public abstract CommitteeFollowUpDto committeeFollowUpToCommitteeFollowUpDto(CommitteeFollowUp followUp);


  @Mapping(target = "updatedDeadline", source = "updatedDate")
  @Mapping(target = "initialDeadline", source = "initialDate")
  public abstract ActionFollowUp actionFollowUpDtoToActionFollowUp(ActionFollowUpDto dto);


  @Mapping(target = "updatedDate", source = "updatedDeadline")
  @Mapping(target = "initialDate", source = "initialDeadline")
  @Mapping(target = "committeeFollowUp", ignore = true)
  public abstract ActionFollowUpDto actionFollowUpToActionFollowUpDto(ActionFollowUp actionFollowUp);


  @Mapping(target = "exCommiteeTitle", source = "executiveCommitteeTitle")
  @Mapping(target = "privateEquityTitle", source = "permanentMember.position.value")
  @Mapping(target = "committeeType", source = "committee.committeeMemberType")
  @Mapping(target = "dealSignatureAndApprovals", source = "dealSignatureAndApprovals", qualifiedByName = "DealSignatureAndApprovalToDealSignatureAndApprovalDto")
  public abstract SignatureDto signatureToSignatureDto(Signature signature);


  @Mapping(target = "executiveCommitteeTitle", source = "exCommiteeTitle")
  @Mapping(target = "dealSignatureAndApprovals", source = "dealSignatureAndApprovals", qualifiedByName = "DealSignatureAndApprovalDtoToDealSignatureAndApproval")
  public abstract Signature signatureDtoToSignature(SignatureDto signatureDto);

  @Named("DealSignatureAndApprovalDtoToDealSignatureAndApproval")
  public abstract DealSignatureAndApproval dealSignatureAndApprovalDtoToDealSignatureAndApproval(
      DealSignatureAndApprovalDto dealSignatureAndApprovalDto);

  @Named("DealSignatureAndApprovalToDealSignatureAndApprovalDto")
  public abstract DealSignatureAndApprovalDto dealSignatureAndApprovalToDealSignatureAndApprovalDto(
      DealSignatureAndApproval dealSignatureAndApproval);

  @Named("DealSignatureAndApprovalToDealSignatureAndApprovalModelDTO")
  @Mapping(target = "dealName", source = "deal.dealName")
  public abstract DealSignatureAndApprovalModelDTO dealSignatureAndApprovalToDealSignatureAndApprovalModelDTO(
          DealSignatureAndApproval dealSignatureAndApproval);

  public abstract PresenceFormDto presenceFormToPresenceFormDto(PresenceForm presenceForm);


  @Mapping(target = "topics", ignore = true)
  public abstract PresenceForm presenceFormDtoToPresenceForm(PresenceFormDto dto);

  public abstract PresenceFormTopic presenceFormTopicDtoToPresenceFormTopic(PresenceFormTopicDto dto);

  @Mapping(target = "presenceForm", ignore = true)
  public abstract PresenceFormTopicDto presenceFormTopicToPresenceFormTopicDto(PresenceFormTopic topic);


  public abstract CommitteeParticipant committeeParticipantDtoToCommitteeParticipant(
      CommitteeParticipantDto dto);


  @Mapping(target = "user", source = "user", qualifiedByName = "aiUserToSimpleAIUserDto")
  public abstract CommitteeParticipantDto committeeParticipantToCommitteeParticipantDto(
      CommitteeParticipant committeeParticipant);

  @Mapping(source = "user.firstName", target = "firstName")
  @Mapping(source = "user.lastName", target = "lastName")
  @Mapping(source = "user.position", target = "position")
  @Mapping(source = "user", target = "name", qualifiedByName = "createFullName")
  public abstract CommitteeParticipantModelDTO committeeParticipantToCommitteeParticipantModelDTO(
          CommitteeParticipant committeeParticipant);


  @Mapping(target = "conditionName", source = "condition")
  public abstract ConditionFollowUp conditionFollowUpDtoToConditionFollowUp(ConditionFollowUpDto dto);


  @Mapping(target = "condition", source = "conditionName")
  @Mapping(target = "committeeFollowUp", ignore = true)
  public abstract ConditionFollowUpDto conditionFollowUpToConditionFollowUpDto(
      ConditionFollowUp conditionFollowUp);


  @Mapping(target = "type", constant = "COMMITTEE_DECISION")
  public abstract CommitteeDecisionParameter committeeDecisionParameterDtoToCommitteeDecisionParameter(
      CommitteeDecisionParameterDto committeeDecisionParameterDto);


  @Mapping(target = "type", constant = "COMMITTEE_DECISION")
  public abstract CommitteeDecisionParameterDto committeeDecisionParameterToCommitteeDecisionParameterDto(
      CommitteeDecisionParameter committeeDecisionParameter);

  @Named("copyCommitteeFollowUp")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "attachement", ignore = true)
  @Mapping(target = "committeTopic", ignore = true)
  public abstract CommitteeFollowUp copyCommitteeFollowUp(CommitteeFollowUp committeeFollowUp);

  @Named("copyCommitteeTopic")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "committeeFollowUps", ignore = true)
  @Mapping(target = "actionsFollowUp", ignore = true)
  @Mapping(target = "conditionsFollowUp", ignore = true)
  public abstract CommitteeTopic copyCommitteeTopic(CommitteeTopic committeeTopic);

  @Named("copyActionFollowUp")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "committeeTopic", ignore = true)
  @Mapping(target = "committeeFollowUp", ignore = true)
  public abstract ActionFollowUp copyActionFollowUp(ActionFollowUp actionFollowUp);

  @Named("copyConditionFollowUp")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "committeeTopic", ignore = true)
  @Mapping(target = "committeeFollowUp", ignore = true)
  public abstract ConditionFollowUp copyConditionFollowUp(ConditionFollowUp conditionFollowUp);

  @Mapping(target = "committeeType", source = "committeeMemberType.value")
  @Mapping(target = "date", source = "date")
  @Mapping(target = "committeeLocation", source = "committeeLocation.value")
  @Mapping(target = "fund", source = "fund.name")
  @Mapping(target = "deals", source = "topics", qualifiedByName = "topicsToStringList")
  public abstract CommitteeMeetingModelDTO committeeMeetingToCommitteeMeetingModelDto(CommitteeMeeting committeeMeeting);

  public abstract List<CommitteeMeetingModelDTO> committeeMeetingListToCommitteeMeetingModelDtoList(List<CommitteeMeeting> committeeMeetings);

  @Named("topicsToStringList")
  public List<String> topicsToStringList(Set<CommitteeTopic> topics) {
    if (topics == null) return List.of();
    return topics.stream()
            .map(t -> t.getDeal() != null ? t.getDeal().getDealName() : null)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
  }
  @Named("dateToString")
  protected String dateToString(Date value) {
    if (value == null) return null;
    return new java.sql.Timestamp(value.getTime())
            .toLocalDateTime()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
  }
  @Named("getDealStatus")
  protected String getDealStatus(CommitteeMeeting committeeMeeting) {
    if (committeeMeeting == null || committeeMeeting.getDeal() == null) return null;
    if (committeeMeeting.getDeal().getDynamicLifeCycle() == null) return null;
    return committeeMeeting.getDeal()
            .getDynamicLifeCycle()
            .getWorkflowInstance()
            .getCurrentStatus()
            .getRelatedConcreteStatus()
            .toString();
  }
  @Mapping(target = "committeeType", source = "committeeMemberType.value")
  @Mapping(target = "date", source = "date", qualifiedByName = "dateToString")
  @Mapping(target = "committeeLocation", source = "committeeLocation.value")
  @Mapping(target = "fundName", source = "fund.name")
  @Mapping(target = "dealName", source = "deal.dealName")
  @Mapping(target = "dealStatus", source = "committeeMeeting", qualifiedByName = "getDealStatus")
  public abstract CommitteeMeetingMiniModelDTO committeeMeetingToCommitteeMeetingMiniModelDTO(CommitteeMeeting committeeMeeting);

  @Named("getMainReasons")
  protected List<String> getMainReasons(List<Parameter> mainReasons){
    return mainReasons.stream().map(Parameter::getValue).toList();
  }
  @Mapping(target = "committeeDecision", source = "committeeDecision.value")
  @Mapping(target = "relatedTo", source = "committeTopic.relatedTo.name")
  @Mapping(target = "dealName", source = "committeTopic.deal.dealName")
  @Mapping(target = "actionsFollowUp", source = "committeTopic.actionsFollowUp")
  @Mapping(target = "conditionsFollowUp", source = "committeTopic.conditionsFollowUp")
  @Mapping(target = "mainReason", source = "mainReason", qualifiedByName = "getMainReasons")
  @Mapping(target = "detailedReason", source = "detailedReason")

  public abstract CommitteeFollowUpModelDTO committeeFollowUpToCommitteeFollowUpModelDTO(CommitteeFollowUp followUp);

  @Mapping(target = "owners", source = "owners", qualifiedByName = "getOwnersName")
  public abstract ActionFollowUpModelDTO actionFollowUpToActionFollowUpModelDTO(ActionFollowUp actionFollowUp);

  @Named("getOwnersName")
  protected List<String> getOwnersName(List<AIUser> users){
    return users.stream().map(AIUser::getFullName).toList();
  }
  @Mapping(target = "owners", source = "owners", qualifiedByName = "getOwnersName")
  @Mapping(target = "status", source = "status.value")
  public abstract ConditionFollowUpModelDTO conditionFollowUpTConditionFollowUpModelDTO(
          ConditionFollowUp conditionFollowUp);

  @Mapping(target = "nonPermanentMember", source = "nonPermanentMember.fullName")
  public abstract PresenceFormModelDTO presenceFormToCommitteePresenceFormModelDTO(PresenceForm presenceForm);

  @Mapping(target = "dealName", source= "committeeTopic.deal.dealName")
  public abstract PresenceFormTopicModelDTO presenceFormTopicToPresenceFormTopicModelDTO(PresenceFormTopic topic);

  @Mapping(target = "executiveCommitteeTitle", source = "executiveCommitteeTitle.value")
  @Mapping(target = "permanentMember", source = "permanentMember.fullName")
  @Mapping(target = "title", source = "permanentMember.position.value")
  @Mapping(target = "dealSignatureAndApprovals", source = "dealSignatureAndApprovals", qualifiedByName = "DealSignatureAndApprovalToDealSignatureAndApprovalModelDTO")
  public abstract SignatureModelDTO signatureToSignatureModelDTO(Signature signature);

  @Mapping(target = "committeeType", source = "committeeMemberType.value")
  @Mapping(target = "date", source = "date", qualifiedByName = "dateToString")
  @Mapping(target = "committeeLocation", source = "committeeLocation.value")
  @Mapping(target = "fundName", source = "fund.name")
  @Mapping(target = "dealName", source = "deal.dealName")
  @Mapping(target = "dealStatus", source = "committeeMeeting", qualifiedByName = "getDealStatus")
  @Mapping(target = "committeeParticipants", source = "committeeParticipants")
  @Mapping(target = "followUps", source = "followUps")

  public abstract CommitteeMeetingDetailsModelDTO committeeMeetingToCommitteeMeetingDetailsModelDTO(CommitteeMeeting committeeMeeting);
}
