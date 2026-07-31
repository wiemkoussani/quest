package com.africinvest.erp.service.impl.committee;

import com.africinvest.erp.converters.mappers.CommitteeMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.committee.*;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.dto.committee.PresenceFormDto;
import com.africinvest.erp.dto.committee.PresenceFormTopicDto;
import com.africinvest.erp.exception.CommitteeDuplicateNonPermanentMemberException;
import com.africinvest.erp.exception.CommitteeDuplicatePermanentMemberException;
import com.africinvest.erp.repository.committee.*;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.service.committee.ICommitteeMeetingService;
import com.africinvest.erp.service.committee.ICommitteePresenceFormsService;
import com.africinvest.utils.audit.AuditUtils;
import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommitteePresenceFormsServiceImpl implements ICommitteePresenceFormsService {

  private final CommitteeUserMembershipRepository committeeUserMembershipRepository;

  private final CommitteeMembershipRepository committeeMembershipRepository;

  private final CommitteeMeetingRepository committeeMeetingRepository;

  private final SignatureRepository signatureRepository;

  private final PresenceFormRepository presenceFormRepository;

  private final CommitteeParticipantRepository committeeParticipantRepository;

  private final ParameterMapper parameterMapper;

  private final PresenceFormTopicRepository presenceFormTopicRepository;

  private final AuditUtils auditUtils;

  private final CompanyRepository companyRepository;

  private final CommitteeMapper committeeMapper;

  private final ICommitteeMeetingService committeeMeetingService;

  @Override
  public List<PresenceFormDto> getPresenceForms(Long committeeId, Integer revisionId) {
    CommitteeMeeting committee = committeeMeetingService.findCommitteeFromRepository(committeeId, revisionId);
    List<PresenceFormDto> formsDto = new ArrayList<>();
    for (PresenceForm presenceForm : committee.getPresenceForms()) {
      PresenceFormDto dto = committeeMapper.presenceFormToPresenceFormDto(presenceForm);
      dto = setExCommitteeTitle(dto, committee);

      formsDto.add(dto);
    }
    return formsDto;
  }

/// CLEAN CODE !!!
  PresenceFormDto setExCommitteeTitle(PresenceFormDto dto, CommitteeMeeting committee) {
    CommitteeMembership committeeMembership = committeeMembershipRepository
        .findFirstByCommitteeMemberTypeValueOrderByIdDesc(
            committee.getCommitteeMemberType().getValue());
    CommitteeUserMembership committeeUserMembership = committeeUserMembershipRepository
        .findByUser_IdAndMembership(dto.getNonPermanentMember().getId(), committeeMembership);
    if (committeeUserMembership != null
        && committeeUserMembership.getExecutiveCommitteeTitle() != null) {
      dto.setExCommiteeTitle(
          parameterMapper.parameterToParameterDto(
              committeeUserMembership.getExecutiveCommitteeTitle()));
    }
    return dto;
  }

  @Override
  @Transactional
  public void saveCommitteePresenceForm(Long committeeId, PresenceFormDto presenceFormDto)
      throws CommitteeDuplicateNonPermanentMemberException, CommitteeDuplicatePermanentMemberException {
    CommitteeMeeting committee = committeeMeetingRepository.findById(committeeId).orElse(null);
    PresenceForm presenceForm = committeeMapper.presenceFormDtoToPresenceForm(presenceFormDto);
    if (presenceFormRepository.findByNonPermanentMemberAndCommittee(
        presenceForm.getNonPermanentMember(),
        committee) != null) {
      throw new CommitteeDuplicateNonPermanentMemberException();
    }
    if (signatureRepository.findByPermanentMemberAndCommittee(presenceForm.getNonPermanentMember(),
        committee) != null) {
      throw new CommitteeDuplicatePermanentMemberException();
    }
    presenceForm.setCommittee(committee);
    PresenceForm savedPresenceForm = presenceFormRepository.save(presenceForm);
    if (committeeParticipantRepository.findByUser_IdAndCommittee(
        presenceForm.getNonPermanentMember().getId(), committee) == null) {
      committee.getCommitteeParticipants().add(committeeParticipantRepository.save(
          new CommitteeParticipant(presenceForm.getNonPermanentMember(), false, committee)));
    }

    presenceForm.getTopics().clear();
    List<PresenceFormTopic> topics = new ArrayList<>();
    for (PresenceFormTopicDto topic : presenceFormDto.getTopics()) {
      PresenceFormTopic presenceFormTopic = committeeMapper.presenceFormTopicDtoToPresenceFormTopic(
          topic);
      presenceFormTopic.setPresenceForm(savedPresenceForm);
      topics.add(presenceFormTopic);
    }
    savedPresenceForm.setTopics(Lists.newArrayList(presenceFormTopicRepository.saveAll(topics)));
    presenceFormRepository.save(savedPresenceForm);
    committeeMeetingRepository.save(committee);
  }

  @Override
  @Transactional
  public void updateCommitteePresenceForm(Long presenceFormId, PresenceFormDto presenceFormDto) {
    PresenceForm retrievedPresenceForm = presenceFormRepository.findById(presenceFormId)
        .orElse(null);
    if (retrievedPresenceForm.getCommittee() != null) {
      CommitteeMeeting committeeMeeting = committeeMeetingRepository.findById(
          retrievedPresenceForm.getCommittee().getId()).orElse(null);
      committeeMeeting.setAuditField(!committeeMeeting.isAuditField());
    }
    if (retrievedPresenceForm.getCommittee().getCompany() != null) {
      Company company = companyRepository.findById(
          retrievedPresenceForm.getCommittee().getCompany().getId()).orElse(null);
      if (company != null) {
        auditUtils.activateDealAudit(company);
      }
    }
    PresenceForm presenceFormReq = committeeMapper.presenceFormDtoToPresenceForm(presenceFormDto);
    retrievedPresenceForm.setTopic(presenceFormReq.getTopic());
    retrievedPresenceForm.setPrivateEquityTitle(presenceFormReq.getPrivateEquityTitle());
    retrievedPresenceForm.setSignature(presenceFormReq.getSignature());
    retrievedPresenceForm.getTopics().clear();
    List<PresenceFormTopic> topics = new ArrayList<>();
    for (PresenceFormTopicDto topic : presenceFormDto.getTopics()) {
      PresenceFormTopic presenceFormTopic = committeeMapper.presenceFormTopicDtoToPresenceFormTopic(
          topic);
      presenceFormTopic.setPresenceForm(retrievedPresenceForm);
      topics.add(presenceFormTopic);
    }
    retrievedPresenceForm.setTopics(
        Lists.newArrayList(presenceFormTopicRepository.saveAll(topics)));
    presenceFormRepository.save(retrievedPresenceForm);
  }

  @Override
  public void deletePresenceForm(Long presenceFormId, Long committeeId) {
    PresenceForm presenceForm = presenceFormRepository.findById(presenceFormId).orElse(null);
    CommitteeMeeting committee = committeeMeetingRepository.findById(committeeId).orElse(null);
    committee.getPresenceForms()
        .removeIf(presForm -> presForm.getId().equals(presenceForm.getId()));
    committee.getCommitteeParticipants().removeIf(
        committeeParticipant -> committeeParticipant.getUser().getId()
            .equals(presenceForm.getNonPermanentMember().getId()));
    committeeParticipantRepository.deleteByUser_IdAndAndCommittee(
        presenceForm.getNonPermanentMember().getId(), committee);
    presenceFormRepository.deleteById(presenceFormId);
    committeeMeetingRepository.save(committee);
  }
}
