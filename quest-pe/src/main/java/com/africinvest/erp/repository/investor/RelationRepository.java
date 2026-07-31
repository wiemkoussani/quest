package com.africinvest.erp.repository.investor;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.investor.Relation;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface RelationRepository extends CrudRepository<Relation, Long>,
    RevisionRepository<Relation, Long, Integer> {


  public List<Relation> findByRelationOwner(AfricinvestEntity relationOwner);


  public void deleteByName_Id(Long id);
}
