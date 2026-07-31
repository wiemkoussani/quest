package com.africinvest.erp.service.committee;

import com.africinvest.erp.agentic.model.signature.SignatureModelDTO;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.dto.committee.SignatureDto;
import com.africinvest.erp.exception.CommitteeDuplicateNonPermanentMemberException;
import com.africinvest.erp.exception.CommitteeDuplicatePermanentMemberException;

import java.util.List;

public interface ICommitteeSignaturesService {

  public List<SignatureDto> getSignatures(Long committeId, Integer revisionId);

  List<SignatureModelDTO> getSignatures(CommitteeMeeting committee);

  public void saveCommitteeSignature(Long committeeId, SignatureDto signatureDto)
      throws CommitteeDuplicatePermanentMemberException, CommitteeDuplicateNonPermanentMemberException;

  void updateCommitteeSignature(Long signatureId, SignatureDto signatureDto);

  public void deleteSignature(Long signatureId, Long committeeId);
}
