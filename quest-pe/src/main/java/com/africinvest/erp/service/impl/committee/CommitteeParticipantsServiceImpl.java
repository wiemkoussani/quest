package com.africinvest.erp.service.impl.committee;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.CommitteeMapper;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.committee.CommitteeParticipant;
import com.africinvest.erp.dto.committee.CommitteeParticipantDto;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.committee.CommitteeParticipantRepository;
import com.africinvest.erp.repository.committee.PresenceFormRepository;
import com.africinvest.erp.repository.committee.SignatureRepository;
import com.africinvest.erp.service.committee.ICommitteeMeetingService;
import com.africinvest.erp.service.committee.ICommitteeMembershipService;
import com.africinvest.erp.service.committee.ICommitteeParticipantsService;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommitteeParticipantsServiceImpl implements ICommitteeParticipantsService {


  private final CommitteeMeetingRepository committeeMeetingRepository;

  private final SignatureRepository signatureRepository;

  private final PresenceFormRepository presenceFormRepository;

  private final CommitteeParticipantRepository committeeParticipantRepository;

  private final AIUserMapper aiUserMapper;

  private final CommitteeMapper committeeMapper;

  private final ICommitteeMembershipService committeeMembershipService;

  private final ICommitteeMeetingService committeeMeetingService;

  @Override
  @Transactional
  public void deleteParticipantsCommittee(Long committeeId, final Long participantId) {
    CommitteeParticipant committeeParticipant = committeeParticipantRepository.findById(
        participantId).orElse(null);
    CommitteeMeeting committee = committeeMeetingRepository.findById(committeeId).orElse(null);
    signatureRepository.deleteByPermanentMemberAndCommittee(committeeParticipant.getUser(),
        committee);
    presenceFormRepository.deleteByNonPermanentMemberAndCommittee(committeeParticipant.getUser(),
        committee);
    committeeParticipant.setCommittee(null);
    committeeParticipantRepository.save(committeeParticipant);
    committee.getCommitteeParticipants()
        .removeIf(participant -> participant.getId().equals(participantId));
    committeeMeetingRepository.save(committee);

  }

  @Override
  public boolean checkSignatureOrPresenceFormExistence(Long committeeId, Long participantId) {
    boolean exist = false;
    CommitteeParticipant committeeParticipant = committeeParticipantRepository.findById(
        participantId).orElse(null);
    CommitteeMeeting committee = committeeMeetingRepository.findById(committeeId).orElse(null);
    if (signatureRepository.findByPermanentMemberAndCommittee(committeeParticipant.getUser(),
        committee) != null ||
        presenceFormRepository.findByNonPermanentMemberAndCommittee(committeeParticipant.getUser(),
            committee) != null) {
      exist = true;
    }
    return exist;
  }


  @Override
  @Transactional
  public CommitteeParticipantDto saveCommitteeParticipant(Long committeeId,
      CommitteeParticipantDto committeeParticipant) {

    CommitteeMeeting committee = committeeMeetingRepository.findById(committeeId).orElse(new CommitteeMeeting());
    List<CommitteeParticipant> committeeParticipants =committee.getCommitteeParticipants();

    CommitteeParticipant participant =
        committeeMapper.committeeParticipantDtoToCommitteeParticipant(committeeParticipant);
    participant.setCommittee(committee);
    participant = committeeParticipantRepository.save(participant);
    committeeMeetingRepository.save(committee);
    committeeMeetingService.createInitialSignaturesAndPresenceForms(committee);
    return committeeMapper.committeeParticipantToCommitteeParticipantDto(participant);


  }

}
