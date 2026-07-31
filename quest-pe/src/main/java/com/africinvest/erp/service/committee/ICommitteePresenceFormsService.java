package com.africinvest.erp.service.committee;

import com.africinvest.erp.dto.committee.PresenceFormDto;
import com.africinvest.erp.exception.CommitteeDuplicateNonPermanentMemberException;
import com.africinvest.erp.exception.CommitteeDuplicatePermanentMemberException;

import java.util.List;

public interface ICommitteePresenceFormsService {

  public List<PresenceFormDto> getPresenceForms(Long committeeId, Integer revisionId);

  public void saveCommitteePresenceForm(Long committeeId, PresenceFormDto presenceFormDto)
      throws CommitteeDuplicateNonPermanentMemberException, CommitteeDuplicatePermanentMemberException;

  void updateCommitteePresenceForm(Long presenceFormId, PresenceFormDto presenceFormDto);

  public void deletePresenceForm(Long presenceFormId, Long committeeId);
}
