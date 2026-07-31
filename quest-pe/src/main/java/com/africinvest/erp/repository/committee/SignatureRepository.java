package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.committee.Signature;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

public interface SignatureRepository extends GenericDeleteRepository<Signature, Long>,
    RevisionRepository<Signature, Long, Integer> {

  @Modifying
  @Query("update Signature sign set sign.committee=null where sign.committee=?1")
  public void deleteCommittee(CommitteeMeeting committee);

  public Signature findByPermanentMemberAndCommittee(AIUser user, CommitteeMeeting committee);

  void deleteByPermanentMemberAndCommittee(AIUser user, CommitteeMeeting committee);

  @Modifying
  @Query("update Signature s set s.permanentMember = null where s.permanentMember.id = ?1")
  void updateOnUserDelete(Long userId);

}
