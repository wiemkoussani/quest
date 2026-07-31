package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.CommitteeOperation;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CommitteeOperationRepository extends CrudRepository<CommitteeOperation, Integer>,
    RevisionRepository<CommitteeOperation, Integer, Integer> {

  public List<CommitteeOperation> findAllByActiveTrue();

  CommitteeOperation findByActiveTrueAndCommitteeMeetingType_Id(Long id);

  CommitteeOperation findByOperationAndActiveIsTrue(String operation);

  @Modifying
  @Query("update CommitteeOperation p set p.active=false where p.committeeMeetingType.id in ?1")
  public void deleteByCommitteeMeetingType(List<Long> ids);
}
