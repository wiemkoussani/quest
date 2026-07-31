package com.africinvest.erp.service.impl.committee;

import com.africinvest.erp.agentic.model.signature.SignatureModelDTO;
import com.africinvest.erp.converters.mappers.CommitteeMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.committee.CommitteeMembership;
import com.africinvest.erp.domain.committee.CommitteeParticipant;
import com.africinvest.erp.domain.committee.CommitteeUserMembership;
import com.africinvest.erp.domain.committee.DealSignatureAndApproval;
import com.africinvest.erp.domain.committee.Signature;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.dto.committee.SignatureDto;
import com.africinvest.erp.exception.CommitteeDuplicateNonPermanentMemberException;
import com.africinvest.erp.exception.CommitteeDuplicatePermanentMemberException;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.committee.CommitteeMembershipRepository;
import com.africinvest.erp.repository.committee.CommitteeParticipantRepository;
import com.africinvest.erp.repository.committee.CommitteeUserMembershipRepository;
import com.africinvest.erp.repository.committee.DealSignatureAndApprovalRepository;
import com.africinvest.erp.repository.committee.PresenceFormRepository;
import com.africinvest.erp.repository.committee.SignatureRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.service.committee.ICommitteeMeetingService;
import com.africinvest.erp.service.committee.ICommitteeSignaturesService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommitteeSignaturesServiceImpl implements ICommitteeSignaturesService {

  private final CommitteeUserMembershipRepository committeeUserMembershipRepository;

  private final CommitteeMembershipRepository committeeMembershipRepository;

  private final CommitteeMeetingRepository committeeMeetingRepository;

  private final SignatureRepository signatureRepository;

  private final PresenceFormRepository presenceFormRepository;

  private final CommitteeParticipantRepository committeeParticipantRepository;

  private final ParameterMapper parameterMapper;

  private final AuditUtils auditUtils;

  private final CompanyRepository companyRepository;

  private final CommitteeMapper committeeMapper;

  private final ICommitteeMeetingService committeeMeetingService;

  private final DealSignatureAndApprovalRepository dealSignatureAndApprovalRepository;

  @Override
  public List<SignatureDto> getSignatures(Long committeId, Integer revisionId) {
    CommitteeMeeting committee = committeeMeetingService.findCommitteeFromRepository(committeId, revisionId);
    List<SignatureDto> signatures = new ArrayList<>();
    for (Signature signature : committee.getSignatures()) {
      SignatureDto signatureDto = committeeMapper.signatureToSignatureDto(signature);
      signatureDto = setExCommitteeTitle(signatureDto, committee);
      signatures.add(signatureDto);
    }
    return signatures;
  }
  @Override
  public List<SignatureModelDTO> getSignatures(CommitteeMeeting committee) {
    List<SignatureModelDTO> signatures = new ArrayList<>();
    for (Signature signature : committee.getSignatures()) {
      SignatureModelDTO signatureModelDTO = committeeMapper.signatureToSignatureModelDTO(signature);
      signatures.add(signatureModelDTO);
    }
    return signatures;
  }


  SignatureDto setExCommitteeTitle(SignatureDto dto, CommitteeMeeting committee) {
    CommitteeMembership committeeMembership = committeeMembershipRepository
        .findFirstByCommitteeMemberTypeValueOrderByIdDesc(
            committee.getCommitteeMemberType().getValue());
    CommitteeUserMembership committeeUserMembership = committeeUserMembershipRepository
        .findByUser_IdAndMembership(dto.getPermanentMember().getId(), committeeMembership);
    if (committeeUserMembership != null && committeeUserMembership.getExecutiveCommitteeTitle() != null) {
      dto.setExCommiteeTitle(
          parameterMapper.parameterToParameterDto(
              committeeUserMembership.getExecutiveCommitteeTitle()));
    }
    return dto;
  }

  @Override
  @Transactional
  public void saveCommitteeSignature(Long committeeId, SignatureDto signatureDto)
      throws CommitteeDuplicatePermanentMemberException, CommitteeDuplicateNonPermanentMemberException {
    CommitteeMeeting committee = committeeMeetingRepository.findById(committeeId).orElse(null);
    Signature signature = committeeMapper.signatureDtoToSignature(signatureDto);
    if (signatureRepository.findByPermanentMemberAndCommittee(signature.getPermanentMember(),
        committee) != null) {
      throw new CommitteeDuplicatePermanentMemberException();
    }
    if (presenceFormRepository.findByNonPermanentMemberAndCommittee(signature.getPermanentMember(),
        committee) != null) {
      throw new CommitteeDuplicateNonPermanentMemberException();
    }
    signature.setCommittee(committee);
    saveDealSignatureAndApproval(signature);
    signatureRepository.save(signature);
    if (committeeParticipantRepository.findByUser_IdAndCommittee(
        signature.getPermanentMember().getId(), committee) == null) {
      committee.getCommitteeParticipants().add(committeeParticipantRepository.save(
          new CommitteeParticipant(signature.getPermanentMember(), true, committee)));
    }
    committeeMeetingRepository.save(committee);
  }

  @Override
  @Transactional
  public void updateCommitteeSignature(Long signatureId, SignatureDto signatureDto) {
    Signature retrievedSignature = signatureRepository.findById(signatureId).orElse(null);
    retrievedSignature.getCommittee()
        .setAuditField(!retrievedSignature.getCommittee().isAuditField());
    if (retrievedSignature.getCommittee().getCompany() != null) {
      Company company = companyRepository.findById(
          retrievedSignature.getCommittee().getCompany().getId()).orElse(null);
      if (company != null) {
        auditUtils.activateDealAudit(company);
      }
    }
    Signature signatureReq = committeeMapper.signatureDtoToSignature(signatureDto);
    retrievedSignature.setVoting(signatureReq.getVoting());
    retrievedSignature.setApproved(signatureReq.getApproved());
    retrievedSignature.setComments(signatureReq.getComments());
    retrievedSignature.setPrivateEquityTitle(signatureReq.getPrivateEquityTitle());
    retrievedSignature.setSignature(signatureReq.getSignature());
    retrievedSignature.setExecutiveCommitteeTitle(signatureReq.getExecutiveCommitteeTitle());
    updateDealSignatureAndApproval(signatureReq, retrievedSignature);
    signatureRepository.save(retrievedSignature);
  }

  @Override
  @Transactional
  public void deleteSignature(Long signatureId, Long committeeId) {
    Signature signature = signatureRepository.findById(signatureId).orElse(null);
    CommitteeMeeting committee = committeeMeetingRepository.findById(committeeId).orElse(null);
    committee.getSignatures().removeIf(sig -> sig.getId().equals(signature.getId()));
    committee.getCommitteeParticipants().removeIf(
        committeeParticipant -> committeeParticipant.getUser().getId()
            .equals(signature.getPermanentMember().getId()));
    committeeParticipantRepository.deleteByUser_IdAndAndCommittee(
        signature.getPermanentMember().getId(), committee);
    signatureRepository.deleteById(signatureId);
    committeeMeetingRepository.save(committee);
  }

  private void saveDealSignatureAndApproval(Signature signature) {
    List<DealSignatureAndApproval> dealSignatureAndApprovals = (List<DealSignatureAndApproval>) dealSignatureAndApprovalRepository.saveAll(
        signature.getDealSignatureAndApprovals());
    signature.setDealSignatureAndApprovals(dealSignatureAndApprovals);
  }

  private void updateDealSignatureAndApproval(Signature signature, Signature retrievedSignature) {
    List<DealSignatureAndApproval> dealSignatureAndApprovals = (List<DealSignatureAndApproval>) dealSignatureAndApprovalRepository.saveAll(
        signature.getDealSignatureAndApprovals());
    retrievedSignature.setDealSignatureAndApprovals(dealSignatureAndApprovals);
  }
}
