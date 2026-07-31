package com.africinvest.migration.partitions.bloc9_3;

import com.africinvest.erp.domain.workflow.TransitionItem;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.workflow.TransitionItemRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_98_0__ChangeOldTransitionItemsCurrenyMandatroyFieldToFinancialsCurrency extends
    BaseJavaMigration {

  private final TransitionItemRepository transitionItemRepository = SpringUtility.getBean(
      TransitionItemRepository.class);


  @Override
  public void migrate(Context context) throws Exception {

    List<TransitionItem> transitionItems = transitionItemRepository.findTransitionItemByMandatoryFieldsContaining(
        MandatoryFieldsEnum.AboutCompany_companyCurrency);
    transitionItems.forEach(transitionItem -> {
      transitionItem.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutCompany_companyCurrency);
      transitionItem.getMandatoryFields().add(MandatoryFieldsEnum.AboutDeal_financialsCurrency);
    });
    transitionItemRepository.saveAll(transitionItems);

  }
}
