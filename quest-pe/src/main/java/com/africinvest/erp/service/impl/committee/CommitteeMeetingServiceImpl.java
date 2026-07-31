package com.africinvest.erp.service.impl.committee;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.committee.*;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.committee.*;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.committee.*;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.specification.CommitteeSpecification;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.committee.ICommitteeFollowUpService;
import com.africinvest.erp.service.committee.ICommitteeMeetingService;
import com.africinvest.erp.service.committee.ICommitteeTopicService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.history.Revision;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommitteeMeetingServiceImpl implements ICommitteeMeetingService {

  private final AIUserRepository aiuserRepository;

  private final CommitteeUserMembershipRepository committeeUserMembershipRepository;

  private final CommitteeMembershipRepository committeeMembershipRepository;

  private final AIUserRepository userRepository;

  private final CommitteeMeetingRepository committeeMeetingRepository;

  private final CommitteeFollowUpRepository followUpRepository;

  private final SignatureRepository signatureRepository;

  private final PresenceFormRepository presenceFormRepository;

  private final CommitteeParticipantRepository committeeParticipantRepository;

  private final ParameterRepository parameterRepository;

  private final ParameterMapper parameterMapper;

  private final AuditUtils auditUtils;

  private final CompanyRepository companyRepository;

  private final AIUserMapper aiUserMapper;

  private final CommitteeMapper committeeMapper;

  private final DocumentMapper documentMapper;

  private final ICommitteeFollowUpService committeeFollowUpService;

  private final IAccessRightsDefaultService accessRightsDefaultService;

  private final IAccessRightsSpecificationService accessRightsSpecificationService;

  private final IComplianceRuleService ruleService;

  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;

  private final DealRepository dealRepository;

  private final DealSnapshotMapper dealSnapshotMapper;

  private final ICommitteeTopicService iCommitteeTopicService;

  @Override
  @Transactional
  public CommitteeMeetingDto saveCommitteeMeeting(CommitteeMeetingDto committeeMeetingDto) {
    CommitteeMeeting committee = committeeMapper.committeeMeetingDtoToCommitteeMeeting(committeeMeetingDto);
    if (committee.getCompany() != null) {
      Company company = companyRepository.findById(committee.getCompany().getId()).orElse(null);
      auditUtils.activateDealAudit(company);
    }
    if (committee.getCommitteeLocation() != null && committee.getCommitteeLocation().getId() == null) {
      Parameter committeeLocation = parameterRepository.save(committee.getCommitteeLocation());
      committee.setCommitteeLocation(committeeLocation);
    }
    committee = committeeMeetingRepository.save(committee);
    this.setCommitteeTopics(committee, committeeMeetingDto);
    accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.COMMITTEE, committee.getId());
    if (committeeMeetingDto.getDocuments() != null) {
      List<Document> documents = new ArrayList<>();
      Document document;
      for (DocumentDto documentDto : committeeMeetingDto.getDocuments()) {
        document = documentMapper.documentDtoToDocument(documentDto);
        documents.add(document);
      }
      committee.getDocuments().addAll(documents);
    }
    /** Set committeeMemebrship / add participants (permanent members)  **/
    CommitteeMembership lastCommitteeMembershipConfig = committeeMembershipRepository.findFirstByCommitteeMemberType_IdOrderByCreationDateDesc(
        committee.getCommitteeMemberType().getId());
    List<CommitteeParticipant> membershipConfigParticipants = new ArrayList<>();
    if (lastCommitteeMembershipConfig == null) {
      lastCommitteeMembershipConfig = getInitialCommitteeMembership(committee.getCommitteeMemberType());
    } else {
      for (CommitteeUserMembership member : lastCommitteeMembershipConfig.getMembers()) {
        if (member.isPermanent()) {
          membershipConfigParticipants.add(new CommitteeParticipant(member.getUser(), member.isPermanent(), committee));
        }
      }
      committee.getCommitteeParticipants()
          .addAll((List<CommitteeParticipant>) committeeParticipantRepository.saveAll(membershipConfigParticipants));
    }
    committee.setCommitteeMembership(lastCommitteeMembershipConfig);

    /** add participants(impermanent members)**/
    List<CommitteeParticipant> committeeParticipants = new ArrayList<>();
    if (committeeMeetingDto.getParticipants() != null) {
      for (AIUserDto userDto : committeeMeetingDto.getParticipants()) {
        AIUser user = aiUserMapper.aiUserDtoToAIUser(userDto);

        if (membershipConfigParticipants.stream().filter(committeeParticipant -> committeeParticipant.getUser().equals(user)).count()
            == 0) {
          committeeParticipants.add(new CommitteeParticipant(user, false, committee));
        }
      }
      committee.getCommitteeParticipants()
          .addAll((List<CommitteeParticipant>) committeeParticipantRepository.saveAll(committeeParticipants));
    }
    /** **/

    if (committeeMeetingDto.getCommitteeLocation() != null && committeeMeetingDto.getCommitteeLocation().getId() == null) {
      committeeMeetingDto.getCommitteeLocation().setType(ParameterTypeEnum.OTHER_COMMITTEE_LOCATION);
      committee.setCommitteeLocation(
          parameterRepository.save(parameterMapper.parameterDtoToParameter(committeeMeetingDto.getCommitteeLocation())));
    }
    CommitteeMeeting savedCommittee = committeeMeetingRepository.save(committee);
    createInitialSignaturesAndPresenceForms(savedCommittee);
    return committeeMapper.committeeMeetingToCommitteeMeetingDto(savedCommittee);
  }

  public void setCommitteeTopics(CommitteeMeeting committee, CommitteeMeetingDto committeeMeetingDto) {
    Set<CommitteeTopicDto> committeeTopics = new HashSet<>();
    Deal deal = dealRepository.findById(committeeMeetingDto.getDeal().getId()).orElse(null);
    if (deal != null) {
      CommitteeTopicDto committeeTopicDto = new CommitteeTopicDto(dealSnapshotMapper.dealToDealSnapshotDto(deal));
      committeeTopics.add(committeeTopicDto);
      iCommitteeTopicService.saveCommitteeTopics(committeeTopics, committee);
    }
  }

  public CommitteeMembership getInitialCommitteeMembership(Parameter committeeMemberType) {
    CommitteeMembership committeeMembershipConfig = new CommitteeMembership(committeeMemberType);
    List<CommitteeUserMembership> members = new ArrayList<>();
    members.addAll(userRepository.findAllActive().stream().map(CommitteeUserMembership::new).collect(Collectors.toList()));
    committeeMembershipConfig.setMembers((List<CommitteeUserMembership>) committeeUserMembershipRepository.saveAll(members));
    return committeeMembershipRepository.save(committeeMembershipConfig);
  }

  @Override
  @Transactional
  public void createInitialSignaturesAndPresenceForms(CommitteeMeeting committee) {
    List<Signature> signatures = new ArrayList<>();
    List<PresenceForm> presenceForms = new ArrayList<>();
    for (CommitteeParticipant committeeParticipant : committee.getCommitteeParticipants()) {
      if (committeeParticipant.isPermanent()) {
        if (signatureRepository.findByPermanentMemberAndCommittee(committeeParticipant.getUser(), committee) == null) {
          signatures.add(new Signature(committeeParticipant.getUser(), committee));
        }
      } else {
        if (presenceFormRepository.findByNonPermanentMemberAndCommittee(committeeParticipant.getUser(), committee) == null) {
          presenceForms.add(new PresenceForm(committeeParticipant.getUser(), committee));
        }
      }
    }
    if (!presenceForms.isEmpty()) {
      for (PresenceForm presenceForm : presenceForms) {
        if (presenceForm.getNonPermanentMember() != null && presenceForm.getNonPermanentMember().getPosition() != null) {
          presenceForm.setPrivateEquityTitle(presenceForm.getNonPermanentMember().getPosition().getValue());
        }
      }
    }
    committee.getSignatures().addAll((List<Signature>) signatureRepository.saveAll(signatures));
    committee.getPresenceForms().addAll((List<PresenceForm>) presenceFormRepository.saveAll(presenceForms));
  }

  @Override
  public ResultListWrapper<CommitteeMeetingDto> getAllCommittees(int page, int itemPerPage) {
    List<CommitteeMeeting> committees = committeeMeetingRepository.findAllByOrderByDateDesc(PageRequest.of(page - 1, itemPerPage))
        .getContent();
    List<CommitteeMeetingDto> committeesDto = new ArrayList<>();
    for (CommitteeMeeting committeeMeeting : committees) {
      committeesDto.add(committeeMapper.committeeMeetingToCommitteeMeetingDto(committeeMeeting));
    }
    long count = committeeMeetingRepository.count();
    return new ResultListWrapper<>(count, committeesDto);
  }


  @Override
  @Transactional
  public ResultListWrapper<CommitteeMeetingGridDto> getCommitteePage(
      CommitteeFilterDto filter, PageRequest page,
      SpecificationConfig specificationConfig, Long ruleId, boolean applyAccessRights) {
    List<CommitteeMeeting> committeeMeetings;
    Long count = 0l;
    if (ruleId == -1) {
      Specification<CommitteeMeeting> specification =
          getCommitteeMeetingSpecification(filter, specificationConfig);
      Specification<CommitteeMeeting> accessRightsSpecification = accessRightsSpecificationService.getCommitteeMeetingSpecification();
      specification = specification.and(accessRightsSpecification);
      Page<CommitteeMeeting> committeeMeetingPage = committeeMeetingRepository.findAll(
          specification, page);
      committeeMeetings = committeeMeetingPage.getContent();
      count = committeeMeetingPage.getTotalElements();
    } else {
      ResultListWrapper<CommitteeMeeting> activitiesCollections =
          ruleService.applyRulePageByIdWithConvertion(ruleId, page, applyAccessRights);
      committeeMeetings = new ArrayList<>(activitiesCollections.getResults());
      count = activitiesCollections.getCount();
    }
    List<CommitteeMeetingGridDto> committeeMeetingDtos = getCommitteeGridDtoAndSetPermissionLevel(committeeMeetings);
    return new ResultListWrapper<>(count, committeeMeetingDtos);
  }

  @Override
  public List<CommitteeMeeting> getCommitteeForModel(CommitteeFilterDto filter){
    PageRequest pageRequest = PageRequest.of(0, Integer.MAX_VALUE);
    SpecificationConfig specificationConfig = new SpecificationConfig("date", "DESC", "", "");

    Specification<CommitteeMeeting> specification = getCommitteeMeetingSpecification(filter, specificationConfig)
            .and(accessRightsSpecificationService.getCommitteeMeetingSpecification());

    return committeeMeetingRepository.findAll(specification, pageRequest).toList();
  }

  public List<CommitteeMeetingGridDto> getCommitteeGridDtoAndSetPermissionLevel(List<CommitteeMeeting> committeeMeetings) {
    Set<OwnedEntity> ownedEntities = new HashSet<>();
    ownedEntities.addAll(committeeMeetings);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getPrivilegeLevelMap(ownedEntities, AccessRightsModuleEnum.COMMITTEE);
    List<CommitteeMeetingGridDto> committeeMeetingDtos = new ArrayList<>();
    for (CommitteeMeeting committeeMeeting : committeeMeetings) {
      CommitteeMeetingGridDto dto = committeeMapper.committeeMeetingToCommitteeMeetingGridDto(committeeMeeting);
      dto.setPermissionLevel(privilegeMap.get(dto.getId()));
      committeeMeetingDtos.add(dto);
    }
    return committeeMeetingDtos;
  }

  private Specification<CommitteeMeeting> getCommitteeMeetingSpecification(
      CommitteeFilterDto filter, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList(
            "committeeLocation.value", "deal.company.alias", "committeeMemberType.value", "fund.name"));
    return Specification.where(
        new EntitySpecification<>(getCommitteeMeetingSpecification(filter), specificationConfig));
  }

  @Override
  public List<CommitteeMeetingGridDto> getAllCommitteeFromSpecification(
      CommitteeFilterDto filter, SpecificationConfig specificationConfig) {
    Specification<CommitteeMeeting> specification =
        getCommitteeMeetingSpecification(filter, specificationConfig);
    specification = specification.and(accessRightsSpecificationService.getCommitteeMeetingSpecification());
    List<CommitteeMeeting> committeeMeetings = committeeMeetingRepository.findAll(specification);

    return committeeMeetings.stream()
        .map(committeeMapper::committeeMeetingToCommitteeMeetingGridDto)
        .toList();
  }


  private CommitteeSpecification getCommitteeMeetingSpecification(CommitteeFilterDto filter) {
    List<Long> locations = filter.getLocations().stream().map(ParameterDto::getId).toList();
    List<Long> participants = filter.getParticipants().stream().map(AIUserDto::getId).toList();
    List<Long> types = filter.getType().stream().map(ParameterDto::getId).toList();

    return new CommitteeSpecification(filter.getStartDate(), locations, participants, types, filter.getDealId(), filter.getDeals(),
        filter.getFunds(), filter.getCompanyId(), filter.getFundId());
  }

  @Override
  public ResultListWrapper<CommitteeMeetingDto> getAllCommitteesByCompany(Long companyId, Integer revisionId, int page, int itemPerPage) {
    List<CommitteeMeeting> committees = findCommitteesByCompanyFromRepository(companyId, revisionId, page, itemPerPage);
    List<CommitteeMeetingDto> committeesDto = new ArrayList<CommitteeMeetingDto>();
    for (CommitteeMeeting committeeMeeting : committees) {
      committeesDto.add(committeeMapper.committeeMeetingToCommitteeMeetingDto(committeeMeeting));
    }
    return new ResultListWrapper<>(Long.valueOf(committeesDto.size()), committeesDto);
  }

  @Override
  public CommitteeMeeting findCommitteeFromRepository(Long id, Integer revisionId) {
    if (revisionId == null) {
      return committeeMeetingRepository.findById(id).orElse(null);
    } else {
      return committeeMeetingRepository.findRevision(id, revisionId).get().getEntity();
    }
  }

  private List<CommitteeMeeting> findCommitteesByCompanyFromRepository(Long id, Integer revisionId, int page, int itemPerPage) {
    if (revisionId == null) {
      return committeeMeetingRepository.findAllByCompanyId(id, PageRequest.of(page - 1, itemPerPage)).getContent();
    } else {
      return committeeMeetingRepository.findCompanyCommitteAtSpecificRevision(id, revisionId, PageRequest.of(page - 1, itemPerPage));
    }
  }

  @Override
  public CommitteeSummaryDto getCommitteeSummaryById(Long id) {
    CommitteeMeeting committee = committeeMeetingRepository.findById(id).orElse(null);
    return committeeMapper.committeeMeetingToCommitteeSummaryDto(committee);
  }

  @Override
  public List<CommitteeMeetingGridDto> getCommitteesByDealId(Long fundId,Long companyId)
  {
      Deal deal = dealRepository.findDealByFundIdAndCompanyIdCombination(fundId, companyId);
      List<CommitteeMeeting> committeeMeetingList= committeeMeetingRepository.findAllByDealId(deal.getId());
      return committeeMeetingList.stream()
              .map(committeeMapper::committeeMeetingToCommitteeMeetingGridDto)
              .toList();
  }


  @Override
  @Transactional
  public void deleteCommittee(Long committeeId) {
    CommitteeMeeting committee = committeeMeetingRepository.findById(committeeId).orElse(null);
    if (committee.getCompany() != null) {
      Company company = companyRepository.findById(committee.getCompany().getId()).orElse(null);
      if (company != null) {
        auditUtils.activateDealAudit(company);
      }
    }
    presenceFormRepository.deleteByCommittee(committee);
    committeeParticipantRepository.deleteCommitteeParticipantByCommittee(committee);
    signatureRepository.deleteCommittee(committee);
    committee.getFollowUps().forEach(committeeFollowUp -> committeeFollowUpService.deleteFollowUp(committeeFollowUp.getId()));
    // followUpRepository.deleteCommittee(committee);
    committeeMeetingRepository.deleteById(committeeId);
  }


  @Override
  @Transactional
  public ResultListWrapper<CommitteeMeetingDto> getFilteredCommittees(CommitteeFilterDto filter, int page, int itemsPerPage) {
    int pageSize = itemsPerPage;
    List<Long> locationFilter = new ArrayList<Long>();
    List<Long> userIds = new ArrayList<Long>();
    List<Long> types = new ArrayList<Long>();
    for (ParameterDto location : filter.getLocations()) {
      locationFilter.add(location.getId());
    }
    for (AIUserDto user : filter.getParticipants()) {
      userIds.add(user.getId());
    }
    for (ParameterDto type : filter.getType()) {
      types.add(type.getId());
    }
    ResultListWrapper<CommitteeMeeting> committees = null;

    committees = committeeMeetingRepository.findCommitteeCustom(filter.getDealId(), types, filter.getStartDate(), locationFilter, userIds,
        PageRequest.of(page - 1, pageSize), true);
    List<CommitteeMeetingDto> committeesDto = new ArrayList<CommitteeMeetingDto>();
    for (CommitteeMeeting committee : committees.getResults()) {
      committeesDto.add(committeeMapper.committeeMeetingToCommitteeMeetingDto(committee));
    }
    return new ResultListWrapper<CommitteeMeetingDto>(committees.getCount(), committeesDto);
  }


  @Override
  public CommitteeFollowUpDto getCommitteeFollowUpRevisionById(Long entityId, Integer revisionNumber) {
    CommitteeFollowUp entity;
    if (revisionNumber == null) {
      entity = followUpRepository.findById(entityId).orElse(null);
    } else {
      entity = followUpRepository.findRevision(entityId, revisionNumber).orElse(null).getEntity();
    }
    return committeeMapper.committeeFollowUpToCommitteeFollowUpDto(entity);
  }

  @Override
  public SignatureDto getCommitteeSignatureRevisionById(Long entityId, Integer revisionNumber) {
    Signature entity;
    if (revisionNumber == null) {
      entity = signatureRepository.findById(entityId).orElse(null);
    } else {
      entity = signatureRepository.findRevision(entityId, revisionNumber).orElse(null).getEntity();
    }
    return committeeMapper.signatureToSignatureDto(entity);
  }

  @Override
  public PresenceFormDto getCommitteePresenceFormMeetingRevisionByI(Long entityId, Integer revisionNumber) {
    PresenceForm entity;
    if (revisionNumber == null) {
      entity = presenceFormRepository.findById(entityId).orElse(null);
    } else {
      entity = presenceFormRepository.findRevision(entityId, revisionNumber).orElse(null).getEntity();
    }
    return committeeMapper.presenceFormToPresenceFormDto(entity);
  }

  @Override
  public List<CommitteeUserMembershipDto> getCommitteeMembershipRevisionById(Long entityId, Integer revisionNumber) {
    List<CommitteeUserMembershipDto> membershipConfig = new ArrayList<>();
    CommitteeMembership lastMembership = committeeMembershipRepository.findRevision(entityId, revisionNumber).get().getEntity();
    List<AIUser> users = aiuserRepository.findAllActive();
    if (lastMembership == null) {
      for (AIUser user : users) {
        membershipConfig.add(new CommitteeUserMembershipDto(aiUserMapper.aiUsertoAIUserDto(user)));
      }
    } else {
      HashMap<Long, CommitteeUserMembership> usersByMembership = new HashMap<>();
      for (CommitteeUserMembership member : lastMembership.getMembers()) {
        usersByMembership.put(member.getUser().getId(), member);
      }
      for (AIUser user : users) {
        if (usersByMembership.get(user.getId()) != null) {
          membershipConfig.add(committeeMapper.committeeUserMembershipToCommitteeUserMembershipDto(usersByMembership.get(user.getId())));
        } else {
          membershipConfig.add(new CommitteeUserMembershipDto(aiUserMapper.aiUsertoAIUserDto(user)));
        }
      }
    }

    return membershipConfig;
  }

  public Page findAllMembership(Long id, int page, int itemPerPage) {
    CommitteeMembership meeting = committeeMembershipRepository.findById(id).get();
    Parameter memberType = meeting.getCommitteeMemberType();
    List<CommitteeMembership> memberships = new ArrayList<CommitteeMembership>();
    List<Object[]> revisions = committeeMeetingRepository.findMemberShipByMemberTypeIdAtSpecificRevision(memberType.getId(), page,
        itemPerPage).getContent();
    List<Revision<Integer, CommitteeMembership>> committeeMembershipRevisions = new ArrayList();
    Iterator var7 = revisions.iterator();

    while (var7.hasNext()) {
      Object[] singleResult = (Object[]) var7.next();
      committeeMembershipRevisions.add(committeeMembershipRepository.findRevision(((CommitteeMembership) singleResult[0]).getId(),
          ((CustomRevisionEntity) singleResult[1]).getId()).get());
    }
    //memberships = committeeMembershipRepository.findCommitteeMembershipByCommitteeMemberType(
    // memberType, PageRequest.of(page, itemPerPage));
    /*List<Revision> revisions1 = new ArrayList<>();
    for (CommitteeMembership committeeMembership : memberships) {
      revisions1.addAll(committeeMembershipRepository.findRevisions(committeeMembership.getId(),
          pageable).get().collect(Collectors.toList()));
    }
    List<CommitteeUserMembership> userMemberships = committeeUserMembershipRepository.findCommitteeUserMembershipByMembershipId(
        id);
    List<Revision> userSubList = revisions1.subList(itemPerPage * (page),
        itemPerPage * (page + 1) > (revisions1.size()) ? revisions1.size()
            : itemPerPage * (page + 1));*/
    final Page result = new PageImpl<>(committeeMembershipRevisions, PageRequest.of(page, itemPerPage),
        committeeMeetingRepository.findMemberShipByMemberTypeIdAtSpecificRevision(memberType.getId(), page, itemPerPage)
            .getTotalElements());
    return result;
  }

  @Override
  public Page findAllMembership(Long id, Pageable pageable) {
    return findAllMembership(id, pageable.getPageNumber(), pageable.getPageSize());
  }


}
