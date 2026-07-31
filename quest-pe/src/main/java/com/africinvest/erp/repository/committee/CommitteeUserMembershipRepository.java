package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.CommitteeMembership;
import com.africinvest.erp.domain.committee.CommitteeUserMembership;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CommitteeUserMembershipRepository extends
    CrudRepository<CommitteeUserMembership, Long>,
    RevisionRepository<CommitteeUserMembership, Long, Integer> {


  CommitteeUserMembership findByUser_IdAndMembership(Long userId, CommitteeMembership membership);


  public void deleteByUser_Id(Long userId);
}
