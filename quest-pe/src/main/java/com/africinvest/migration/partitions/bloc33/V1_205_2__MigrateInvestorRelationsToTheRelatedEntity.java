package com.africinvest.migration.partitions.bloc33;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.relations.BidirectionalRelation;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.relations.BidirectionalRelationRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import java.util.Optional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_205_2__MigrateInvestorRelationsToTheRelatedEntity extends
    BaseJavaMigration {

  private final BidirectionalRelationRepository bidirectionalRelationRepository =
      SpringUtility.getBean(BidirectionalRelationRepository.class);

  private final InvestorRepository investorRepository =
      SpringUtility.getBean(InvestorRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<BidirectionalRelation> relatedWithInvestors = bidirectionalRelationRepository
        .findByRelationOwner_Type(AfricinvestEntityEnumType.INVESTOR);

    relatedWithInvestors.forEach(relation -> {

      Optional<Investor> investor = investorRepository.findById(
          relation.getRelationOwner().getId());

      investor.ifPresent(
          value -> relation.setRelationOwner(value.getInvestorEntity())
      );

    });
  }

}
