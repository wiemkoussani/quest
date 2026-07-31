package com.africinvest.erp.service.committee;

import com.africinvest.erp.dto.committee.CommitteeParticipantDto;
import org.springframework.transaction.annotation.Transactional;

public interface ICommitteeParticipantsService {

  @Transactional
  CommitteeParticipantDto saveCommitteeParticipant(Long committeeId,
                                                   CommitteeParticipantDto committeeParticipant);

  public void deleteParticipantsCommittee(Long committeeId, Long participantId);

  boolean checkSignatureOrPresenceFormExistence(Long committeeId, Long participantId);


}
