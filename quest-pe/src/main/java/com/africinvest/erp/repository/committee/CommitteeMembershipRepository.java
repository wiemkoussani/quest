package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.CommitteeMembership;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CommitteeMembershipRepository extends CrudRepository<CommitteeMembership, Long>,
    RevisionRepository<CommitteeMembership, Long, Integer> {

  CommitteeMembership findFirstByCommitteeMemberTypeValueOrderByIdDesc(String value);


  CommitteeMembership findFirstByCommitteeMemberType_IdOrderByCreationDateDesc(Long memebrTypeId);


}
