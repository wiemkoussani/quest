package com.africinvest.migration.partitions.bloc33;

import com.africinvest.erp.domain.investor.Relation;
import com.africinvest.erp.domain.parameter.BidirectionalRelationParameter;
import com.africinvest.erp.domain.relations.BidirectionalRelation;
import com.africinvest.erp.repository.investor.RelationRepository;
import com.africinvest.erp.repository.parameter.BidirectionalRelationParameterRepository;
import com.africinvest.erp.repository.relations.BidirectionalRelationRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_205_1__MigrateUnidirectionalRelationsToBidirectional extends
    BaseJavaMigration {


  private final RelationRepository relationRepository =
      SpringUtility.getBean(RelationRepository.class);

  private final BidirectionalRelationParameterRepository bidirectionalRelationParameterRepository =
      SpringUtility.getBean(BidirectionalRelationParameterRepository.class);

  private final BidirectionalRelationRepository bidirectionalRelationRepository =
      SpringUtility.getBean(BidirectionalRelationRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    Iterable<Relation> relations = relationRepository.findAll();
    List<BidirectionalRelation> bidirectionalRelationList = new ArrayList<>();
    for (Relation relation : relations) {
      if (relation.getRole() == null || relation.getRole().getValue() == null) {
        continue;
      }
      if (relation.getRelationOwner() == null || relation.getRelationOwner().getSummary() == null) {
        continue;
      }
      if (relation.getName() == null || relation.getName().getSummary() == null) {
        continue;
      }

      BidirectionalRelationParameter relationType = bidirectionalRelationParameterRepository
          .findByOriginalLink(relation.getRole().getValue());

      BidirectionalRelation bidirectionalRelation = new BidirectionalRelation();
      bidirectionalRelation.setRelationOwner(relation.getRelationOwner().getSummary());
      bidirectionalRelation.setOriginalLink(false);
      bidirectionalRelation.setRelationType(relationType);
      bidirectionalRelationRepository.save(bidirectionalRelation);

      BidirectionalRelation oppositeRelation = new BidirectionalRelation();
      oppositeRelation.setRelationOwner(relation.getName().getSummary());
      oppositeRelation.setOriginalLink(true);
      oppositeRelation.setRelationType(relationType);
      oppositeRelation.setDescription(relation.getDescription());
      oppositeRelation.setOpposite(bidirectionalRelation);

      bidirectionalRelation.setOpposite(oppositeRelation);

      bidirectionalRelationRepository.save(bidirectionalRelation);
    }

  }
}
