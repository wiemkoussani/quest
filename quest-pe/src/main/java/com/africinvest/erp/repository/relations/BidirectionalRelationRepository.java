package com.africinvest.erp.repository.relations;

import com.africinvest.erp.domain.relations.BidirectionalRelation;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;

public interface BidirectionalRelationRepository
    extends JpaRepository<BidirectionalRelation, Long>,
    BidirectionalRelationRepositoryCustom,
    JpaSpecificationExecutor<BidirectionalRelation>,
        RevisionRepository<BidirectionalRelation, Long, Integer>, GenericDeleteRepository<BidirectionalRelation, Long> {

  List<BidirectionalRelation> findByRelationOwner_Type(AfricinvestEntityEnumType type);

  List<BidirectionalRelation> findByRelationOwner_Id(Long relationOwnerId);

  @Query("select count(*) from BidirectionalRelation br where br.relationOwner.id= :ownerId")
  Long findElementNumbers(Long ownerId);

  void deleteAllByRelationOwner_IdOrOpposite_RelationOwner_Id(
      Long relationOwnerId, Long oppositeId);

  @Query("select d.id from BidirectionalRelation as d")
  List<Long> findAll_Id();
}
