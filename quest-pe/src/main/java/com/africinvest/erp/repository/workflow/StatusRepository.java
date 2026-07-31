package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.Status;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StatusRepository extends CrudRepository<Status, Long>,
    RevisionRepository<Status, Long, Integer> {

  public Status findByLabel(String label);

  @NativeQuery("select * from status where ORIGINAL_STATUS_ID in ?1")
  List<Status> extractSynonyms(Set<Long> ids);

  public Optional<List<Status>> findAllByLabel(String label);

  @Query("select s from Status s where s.relatedConcreteStatus is null")
  List<Status> findByRelatedConcreteStatusNull();
}
