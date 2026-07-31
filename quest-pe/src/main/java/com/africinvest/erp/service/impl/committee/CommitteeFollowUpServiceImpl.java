package com.africinvest.erp.service.impl.committee;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.CommitteeMapper;
import com.africinvest.erp.domain.accessRights.DefaultPermissionType;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.committee.*;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.committee.ActionFollowUpDto;
import com.africinvest.erp.dto.committee.CommitteeFollowUpDto;
import com.africinvest.erp.dto.committee.ConditionFollowUpDto;
import com.africinvest.erp.dto.committee.FollowUpFilter;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsCommitteeFollowUpSpecification;
import com.africinvest.erp.repository.committee.*;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.specification.CommitteeFollowUpSpecification;
import com.africinvest.erp.service.Commons.IAsynchronousReminderService;
import com.africinvest.erp.service.Commons.IEmailService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.committee.ICommitteeFollowUpService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.utils.audit.AuditUtils;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import com.google.common.collect.Lists;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommitteeFollowUpServiceImpl implements ICommitteeFollowUpService {

  private final CommitteeMeetingRepository committeeMeetingRepository;

  private final CommitteeFollowUpRepository followUpRepository;

  private final IMailSender mailSender;

  private final DealRepository dealRepository;

  private final CommitteeTopicRepository committeeTopicRepository;

  private final ActionFollowUpRepository actionFollowUpRepository;

  private final ConditionFollowUpRepository conditionFollowUpRepository;

  private final CommitteeMapper committeeMapper;

  private final IEmailService emailService;

  private final SessionBean sessionBean;

  private final IAsynchronousReminderService asynchronousReminderService;

  private final AuditUtils auditUtils;

  private final CompanyRepository companyRepository;

  private final IAccessRightsDefaultService accessRightsDefaultService;

  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;

  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;

  private final DealSignatureAndApprovalRepository dealSignatureAndApprovalRepository;

  private final IDocumentService documentService;

  @Override
  @Transactional
  public ResultListWrapper<CommitteeFollowUpDto> getFollowUpsPageFromSpecification(FollowUpFilter filter, PageRequest page,
      SpecificationConfig specificationConfig, Integer revisionId) {
    specificationConfig.setSearchFields(Arrays.asList("discussion", "committeTopic.description", "committeTopic.deal.company.name",
        "committeTopic.deal.firstInvestment.investmentEntity.name"));
    Specification<CommitteeFollowUp> specification = Specification.where(new EntitySpecification<CommitteeFollowUp>(
        new CommitteeFollowUpSpecification(filter.getCommitteeId(), filter.getFundId(), filter.getDealId(), filter.getCompanyId()),
        specificationConfig));
    AccessRightsCommitteeFollowUpSpecification accessRightsSpecification = accessRightsSpecificationService.getCommitteeFollowUpSpecification();
    List<CommitteeFollowUp> followUps = findFollowUpsAtSpecificRevision(specification.and(accessRightsSpecification),
        filter.getCommitteeId(), page, revisionId);
    Long count = countFollowUps(specification, filter.getCommitteeId(), page, revisionId);

    List<CommitteeFollowUpDto> committeeFollowUpDtos = setPermissionLevel(followUps);

    return new ResultListWrapper<>(count, committeeFollowUpDtos);
  }


  List<CommitteeFollowUpDto> setPermissionLevel(List<CommitteeFollowUp> committeeFollowUps) {
    List<CommitteeFollowUpDto> dtoList = Lists.newArrayList();

    Set<OwnedEntity> ownedEntitiesCompany = new HashSet<>();
    Set<OwnedEntity> ownedEntitiesFund = new HashSet<>();
    Set<OwnedEntity> ownedEntitiesDeal = new HashSet<>();
    ownedEntitiesFund.addAll(
        committeeFollowUps.stream().map(CommitteeFollowUp::getCommitteTopic).map(CommitteeTopic::getDeal)
            .filter(deal -> deal != null && deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null)
            .map(Deal::getFirstInvestment).map(
                InvestmentEntity::getInvestmentEntity).collect(Collectors.toSet()));
    ownedEntitiesFund.addAll(
        committeeFollowUps.stream().map(CommitteeFollowUp::getCommitteTopic).map(CommitteeTopic::getDeal)
            .filter(deal -> deal != null && deal.getCoInvestments() != null)
            .map(Deal::getCoInvestments)
            .flatMap(Collection::stream)
            .map(
                InvestmentEntity::getInvestmentEntity).collect(Collectors.toSet()));
    ownedEntitiesCompany.addAll(
        committeeFollowUps.stream().map(CommitteeFollowUp::getCommitteTopic).map(CommitteeTopic::getDeal)
            .filter(deal -> deal != null && deal.getCompany() != null)
            .map(Deal::getCompany)
            .collect(Collectors.toSet()));
    ownedEntitiesDeal.addAll(
        committeeFollowUps.stream().map(CommitteeFollowUp::getCommitteTopic).map(CommitteeTopic::getDeal)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));

    Map<Long, Long> companyPrivilegeMap = accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(ownedEntitiesCompany
        , AccessRightsStaticSectionEnum.COMPANY_COMMITTEE);
    Map<Long, Long> fundPrivilegeMap = accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(ownedEntitiesFund
        , AccessRightsStaticSectionEnum.FUND_COMMITTEE);
    Map<Long, Long> dealPrivilegeMap = accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(ownedEntitiesDeal,
        AccessRightsStaticSectionEnum.PIPELINE_COMMITTEE);

    List<DefaultPermissionType> editPermissionType = accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(

        AccessRightsStaticSectionEnum.COMMITTEE_FOLLOW_UP);
    List<DefaultPermissionType> viewPermissionType = accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(

        AccessRightsStaticSectionEnum.COMMITTEE_FOLLOW_UP);

    Set<Long> permittedEntitiesEdit = accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(
        sessionBean.getUserId(),
        AccessRightsStaticSectionEnum.PIPELINE_COMMITTEE);
    Set<Long> permittedEntitiesView = accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(
        sessionBean.getUserId(),
        AccessRightsStaticSectionEnum.PIPELINE_COMMITTEE);

    for (CommitteeFollowUp followUp : committeeFollowUps) {
      CommitteeFollowUpDto dto = committeeMapper.committeeFollowUpToCommitteeFollowUpDto(followUp);

      Long level = PrivilegeLevelsConstants.NO_ACCESS;
      if (!editPermissionType.isEmpty() || permittedEntitiesEdit.contains(dto.getId())) {
        level = PrivilegeLevelsConstants.FULL_ACCESS;
      } else if (!viewPermissionType.isEmpty() || permittedEntitiesView.contains(dto.getId())) {
        level = PrivilegeLevelsConstants.VIEW_ACCESS;
      }
      Set<Long> privilegeLevels = new HashSet<>();
      Deal deal = followUp.getCommitteTopic().getDeal();
      privilegeLevels.add(level);
      if (deal != null) {
        privilegeLevels.add(companyPrivilegeMap.getOrDefault(deal.getCompany().getId(), PrivilegeLevelsConstants.NO_ACCESS));
        privilegeLevels.add(dealPrivilegeMap.getOrDefault(deal.getId(), PrivilegeLevelsConstants.NO_ACCESS));
        if (deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null) {
          privilegeLevels.add(
              fundPrivilegeMap.getOrDefault(deal.getFirstInvestment().getInvestmentEntity().getId(), PrivilegeLevelsConstants.NO_ACCESS));
        }
        deal.getCoInvestments().forEach(investment -> {
          privilegeLevels.add(
              fundPrivilegeMap.getOrDefault(investment.getInvestmentEntity().getId(), PrivilegeLevelsConstants.NO_ACCESS));

        });
      }
      level = privilegeLevels.stream().max(Long::compareTo).orElse(PrivilegeLevelsConstants.NO_ACCESS);
      dto.setPermissionLevel(level);
      dtoList.add(dto);
    }
    return dtoList;
  }

  @Override
  public ResultListWrapper<CommitteeFollowUpDto> getCommitteeFollowUps(Long committeeId, Integer revisionId) {
    CommitteeMeeting committee = findCommitteeFromRepository(committeeId, revisionId);
    List<CommitteeFollowUp> followUps = committee.getFollowUps();
    List<CommitteeFollowUpDto> followUpsDto = new ArrayList<CommitteeFollowUpDto>();
    for (CommitteeFollowUp followUp : followUps) {
      followUpsDto.add(committeeMapper.committeeFollowUpToCommitteeFollowUpDto(followUp));
    }
    return new ResultListWrapper<>((long) followUpsDto.size(), followUpsDto);
  }

  @Override
  @Transactional
  public void deleteFollowUp(Long followUpId) {
    CommitteeFollowUp followUp = followUpRepository.findById(followUpId).orElse(null);
    if (followUp.getCommitteTopic() != null && followUp.getCommittee() != null) {
      committeeMeetingRepository.deleteCommitteeTopicRelation(followUp.getCommitteTopic().getId(), followUp.getCommittee().getId());
    }
    followUpRepository.deleteFollowUpDocument(followUpId);
    deleteActionsByFollowUpId(followUpId);
    deleteConditionsByFollowUpId(followUpId);
    followUpRepository.deleteById(followUpId);
  }

  @Override
  public void sendAlertToOwner(Long actionFollowUpId) {
    ActionFollowUp actionFollowUp = actionFollowUpRepository.findById(actionFollowUpId).orElse(null);
    sendAlertToOwner(actionFollowUp);
  }

  @Override
  public ResultListWrapper<CommitteeFollowUpDto> getCommitteeFollowUpByDealId(Long dealId) {
    List<CommitteeFollowUp> followUps = committeeTopicRepository.findAllCommitteeFollowUpByDealId(dealId);
    List<CommitteeFollowUpDto> result = followUps.stream()
        .map(committeeFollowUp -> committeeMapper.committeeFollowUpToCommitteeFollowUpDto(committeeFollowUp)).toList();
    return new ResultListWrapper<CommitteeFollowUpDto>(result.stream().count(), result);
  }

  @Override
  public ResultListWrapper<CommitteeFollowUpDto> getCommitteeFollowUpByFundId(Long fundId) {
    List<Long> dealIds = dealRepository.findByFundId(fundId);
    List<CommitteeFollowUp> followUps = committeeTopicRepository.findAllCommitteeFollowUpByDealIds(dealIds);
    List<CommitteeFollowUpDto> result = followUps.stream()
        .map(committeeFollowUp -> committeeMapper.committeeFollowUpToCommitteeFollowUpDto(committeeFollowUp)).toList();
    return new ResultListWrapper<CommitteeFollowUpDto>(result.stream().count(), result);
  }

  @Override
  public ResultListWrapper<CommitteeFollowUpDto> getCommitteeFollowUpByCompanyId(Long companyId) {
    List<Long> dealIds = dealRepository.findByCompanyId(companyId).stream().map(Deal::getId).toList();
    List<CommitteeFollowUp> followUps = committeeTopicRepository.findAllCommitteeFollowUpByDealIds(dealIds);
    List<CommitteeFollowUpDto> result = followUps.stream()
        .map(committeeFollowUp -> committeeMapper.committeeFollowUpToCommitteeFollowUpDto(committeeFollowUp)).toList();
    return new ResultListWrapper<CommitteeFollowUpDto>(result.stream().count(), result);
  }

  @Override
  public List<CommitteeFollowUp> getCommitteeFollowUpByCommitteeId(Long committeeId) {

    Specification<CommitteeFollowUp> specification = buildFollowUpSpecification(committeeId);
    Specification<CommitteeFollowUp> specificationWithAccess = specification
            .and(accessRightsSpecificationService.getCommitteeFollowUpSpecification());

    PageRequest pageRequest = PageRequest.of(0, Integer.MAX_VALUE);

    return  findFollowUpsAtSpecificRevision(specificationWithAccess, committeeId, pageRequest, null);
  }

  private Specification<CommitteeFollowUp> buildFollowUpSpecification(Long committeeId) {
    SpecificationConfig config = new SpecificationConfig("id", "DESC", "", "");
    return Specification.where(
            new EntitySpecification<>(new CommitteeFollowUpSpecification(committeeId, null, null, null), config)
    );
  }

  public CommitteeMeeting findCommitteeFromRepository(Long id, Integer revisionId) {
    if (revisionId == null) {
      return committeeMeetingRepository.findById(id).orElse(null);
    } else {
      return committeeMeetingRepository.findRevision(id, revisionId).get().getEntity();
    }
  }

  private void sendAlertToOwner(ActionFollowUp actionFollowUp) {

    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.FOLLOW_UP_ALERT);
    List<String> ownersEmails = new ArrayList<String>();
    ownersEmails = actionFollowUp.getOwners().stream().map(owner -> owner.getEmail()).collect(Collectors.toList());
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTags(mailBody, actionFollowUp);
    Mail mail = new Mail();
    mail.setMailSubject("Follow Up Alert");
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailCc(new String[]{});
    mailSender.sendContactMailFromClassToMany(ownersEmails.toArray(new String[ownersEmails.size()]), mail, this.getClass().getSimpleName());
  }

  public void deleteActionsByFollowUpId(Long followUpId) {
    List<ActionFollowUp> actions = actionFollowUpRepository.findByCommitteeFollowUp_Id(followUpId);
    List<Long> actionIds = actions.stream().map(action -> action.getId()).collect(Collectors.toList());
    if (!actionIds.isEmpty()) {
      actionFollowUpRepository.deleteActionFollowUpOwners(actionIds);
    }
    actionFollowUpRepository.deleteByCommitteeFollowUp_Id(followUpId);
  }

  public void deleteConditionsByFollowUpId(Long followUpId) {
    List<ConditionFollowUp> conditionFollowUps = conditionFollowUpRepository.findByCommitteeFollowUp_Id(followUpId);
    List<Long> conditionsIds = conditionFollowUps.stream().map(condition -> condition.getId()).collect(Collectors.toList());
    if (!conditionsIds.isEmpty()) {
      conditionFollowUpRepository.deleteConditionFollowUpOwners(conditionsIds);
    }
    conditionFollowUpRepository.deleteByCommitteeFollowUp_Id(followUpId);
  }

  List<CommitteeFollowUp> findFollowUpsAtSpecificRevision(Specification<CommitteeFollowUp> specification, Long committeeId,
      PageRequest page, Integer revisionId) {
    if (revisionId == null) {
      return followUpRepository.findAll(specification, page).getContent();
    } else {
      if (committeeId != null) {
        return committeeMeetingRepository.findCommitteFollowUpByCommitteeIdAtSpecificRevision(committeeId, revisionId, page).getContent();
      } else {
        return new ArrayList<CommitteeFollowUp>();
      }
    }
  }

  Long countFollowUps(Specification<CommitteeFollowUp> specification, Long committeeId, PageRequest page, Integer revisionId) {
    if (revisionId == null) {
      return followUpRepository.count(specification);
    } else {
      if (committeeId != null) {
        return committeeMeetingRepository.findCommitteFollowUpByCommitteeIdAtSpecificRevision(committeeId, revisionId, page)
            .getTotalElements();
      } else {
        return 0L;
      }
    }
  }

  @Transactional
  public void saveCommitteeFollowUp(Long committeeId, CommitteeFollowUpDto followUpDto) {
    CommitteeFollowUp followUp = committeeMapper.committeeFollowUpDtoToCommitteeFollowUp(followUpDto);
    CommitteeMeeting committee = committeeMeetingRepository.findById(committeeId).orElse(null);
    if (committee.getCompany() != null) {
      Company company = companyRepository.findById(committee.getCompany().getId()).orElse(null);
      if (company != null) {
        auditUtils.activateDealAudit(company);
      }
    }
    committee.setAuditField(!committee.isAuditField());
    followUp.setCommittee(committee);
    if (followUp.getId() != null) {
      CommitteeFollowUp followUpDom = followUpRepository.findById(followUp.getId()).orElse(null);

      deleteOldActionFollowUps(followUpDto, followUpDom);

      deleteOldConditionFollowUps(followUpDto, followUpDom);
    }
    documentService.removeStagingTagFromDocuments(followUp.getAttachement());
    CommitteeFollowUp savedFollowUp = followUpRepository.save(followUp);
    CommitteeTopic convertedCommitteeTopic = saveCommitteeTopic(followUpDto, followUp, committee,
        savedFollowUp);
    saveCommitteeActionFollowUps(followUpDto, convertedCommitteeTopic, savedFollowUp);

    saveCommitteeConditionFollowUps(followUpDto, convertedCommitteeTopic, savedFollowUp);
    followUpRepository.save(savedFollowUp);
  }

  public void saveCommitteeConditionFollowUps(CommitteeFollowUpDto followUpDto, CommitteeTopic convertedCommitteeTopic,
      CommitteeFollowUp savedFollowUp) {
    List<ConditionFollowUp> conditionFollowUps = new ArrayList<>();
    for (ConditionFollowUpDto conditionFollowUpDto : followUpDto.getCommitteeTopic().getConditionsFollowUp()) {
      ConditionFollowUp newCd = committeeMapper.conditionFollowUpDtoToConditionFollowUp(conditionFollowUpDto);
      newCd.setCommitteeTopic(convertedCommitteeTopic);
      newCd.setCommitteeFollowUp(savedFollowUp);

      conditionFollowUps.add(newCd);
    }

    conditionFollowUpRepository.saveAll(conditionFollowUps);
    convertedCommitteeTopic.setConditionsFollowUp(conditionFollowUps);
  }

  public void saveCommitteeActionFollowUps(CommitteeFollowUpDto followUpDto, CommitteeTopic convertedCommitteeTopic,
      CommitteeFollowUp savedFollowUp) {
    convertedCommitteeTopic.getActionsFollowUp().clear();
    List<ActionFollowUp> actions = new ArrayList<>();
    AIUser organizer = sessionBean.getUser();
    for (ActionFollowUpDto action : followUpDto.getCommitteeTopic().getActionsFollowUp()) {
      ActionFollowUp convertedAction = committeeMapper.actionFollowUpDtoToActionFollowUp(action);
      convertedAction.setCommitteeTopic(convertedCommitteeTopic);
      if (action.getId() == null) {
        convertedAction.setCommitteeFollowUp(savedFollowUp);
        emailService.sendNow("Decision",
            () -> asynchronousReminderService.sendFollowUpDecisionReminderMail(convertedAction, organizer, convertedAction.getOwners()));
      } else {
        ActionFollowUp oldAction = actionFollowUpRepository.findById(action.getId()).orElse(null);
        convertedAction.setCommitteeFollowUp(oldAction.getCommitteeFollowUp());
        List<AIUser> newOwners = getNewOwners(oldAction, convertedAction);
        if (newOwners.size() > 0) {
          emailService.sendNow("Decision",
              () -> asynchronousReminderService.sendFollowUpDecisionReminderMail(convertedAction, organizer, newOwners));
        }
      }
      actions.add(convertedAction);
    }
    convertedCommitteeTopic.setActionsFollowUp(Lists.newArrayList(actionFollowUpRepository.saveAll(actions)));
    committeeTopicRepository.save(convertedCommitteeTopic);
  }

  public CommitteeTopic saveCommitteeTopic(CommitteeFollowUpDto followUpDto, CommitteeFollowUp followUp, CommitteeMeeting committee,
      CommitteeFollowUp savedFollowUp) {
    CommitteeTopic convertedCommitteeTopic = followUp.getCommitteTopic();
    if (followUpDto.getCommitteeTopic().getDeal() != null) {
      Deal deal = dealRepository.findById(followUpDto.getCommitteeTopic().getDeal().getId()).orElse(null);
      convertedCommitteeTopic.setDeal(deal);
    }

    if (convertedCommitteeTopic.getId() == null) {
      convertedCommitteeTopic = committeeTopicRepository.save(convertedCommitteeTopic);
      for (Signature signature : committee.getSignatures()) {
        DealSignatureAndApproval dealSignatureAndApproval = dealSignatureAndApprovalRepository.save(
            new DealSignatureAndApproval(false, false, convertedCommitteeTopic.getDeal()));
        signature.getDealSignatureAndApprovals().add(dealSignatureAndApproval);
      }
    }
    convertedCommitteeTopic.getCommitteeFollowUps().add(savedFollowUp);
    savedFollowUp.setCommitteTopic(convertedCommitteeTopic);
    convertedCommitteeTopic.getCommitteeMeetings().add(committee);
    committee.getTopics().add(convertedCommitteeTopic);
    committeeMeetingRepository.save(committee);
    return convertedCommitteeTopic;
  }

  public void deleteOldConditionFollowUps(CommitteeFollowUpDto followUpDto, CommitteeFollowUp followUpDom) {
    List<Long> remainingConditions = followUpDto.getCommitteeTopic().getConditionsFollowUp().stream()
        .map(conditionFollowUpDto -> conditionFollowUpDto.getId()).toList();
    List<ConditionFollowUp> conditionsToBeDeleted = new ArrayList<>();

    followUpDom.getCommitteTopic().getConditionsFollowUp().stream().forEach(conditionFollowUp -> {
      if (!remainingConditions.contains(conditionFollowUp.getId())) {
        conditionsToBeDeleted.add(conditionFollowUp);
      }
    });
    conditionFollowUpRepository.deleteAll(conditionsToBeDeleted);
  }

  public void deleteOldActionFollowUps(CommitteeFollowUpDto followUpDto, CommitteeFollowUp followUpDom) {
    List<Long> remainingActions = followUpDto.getCommitteeTopic().getActionsFollowUp().stream()
        .map(actionFollowUpDto -> actionFollowUpDto.getId()).toList();
    List<ActionFollowUp> actionsToBeDeleted = new ArrayList<>();
    followUpDom.getCommitteTopic().getActionsFollowUp().stream().forEach(actionFollowUp -> {
      if (!remainingActions.contains(actionFollowUp.getId())) {
        actionsToBeDeleted.add(actionFollowUp);
      }
    });

    actionFollowUpRepository.deleteAll(actionsToBeDeleted);
  }

  public List<AIUser> getNewOwners(ActionFollowUp oldAction, ActionFollowUp newAction) {
    List<AIUser> owners = new ArrayList<>();
    for (AIUser owner : newAction.getOwners()) {
      AIUser existUser = oldAction.getOwners().stream().filter(oldOwner -> owner.getId().equals(oldOwner.getId())).findFirst().orElse(null);
      if (existUser == null) {
        owners.add(owner);
      }
    }
    return owners;
  }
}
