package com.africinvest.migration.partitions.bloc47;

import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.relations.BidirectionalRelationRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_262_0__DeleteDynamicLinksAndBidirectionalLinksPointedOnInvalidEntity
    extends BaseJavaMigration {

  private final DynamicLinkRepository dynamicLinkRepository =
      SpringUtility.getBean(DynamicLinkRepository.class);

  private final BidirectionalRelationRepository bidirectionalRelationRepository =
      SpringUtility.getBean(BidirectionalRelationRepository.class);
  AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  @Override
  public void migrate(Context context) throws Exception {
    List<Long> idListDynamicLink = dynamicLinkRepository.findAll_Id();
    List<Long> idListBidirectional = bidirectionalRelationRepository.findAll_Id();
    for (Long id : idListDynamicLink) {
      try {
        dynamicLinkRepository.customFindById(id);
      } catch (Exception e) {
        dynamicLinkRepository.customDeleteById(id);
      }
    }
  }
}
