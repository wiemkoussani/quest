package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.CommitteMembership;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CommitteMembershipRepository extends GenericDeleteRepository<CommitteMembership, Long>,
    RevisionRepository<CommitteMembership, Long, Integer> {

  public void deleteByCompany_Id(Long companyId);
  

}
