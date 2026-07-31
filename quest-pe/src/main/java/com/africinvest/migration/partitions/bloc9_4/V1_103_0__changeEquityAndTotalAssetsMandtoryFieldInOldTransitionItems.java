package com.africinvest.migration.partitions.bloc9_4;

import com.africinvest.erp.domain.workflow.TransitionItem;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.workflow.TransitionItemRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_103_0__changeEquityAndTotalAssetsMandtoryFieldInOldTransitionItems extends
    BaseJavaMigration {


  private final TransitionItemRepository transitionItemRepository = SpringUtility.getBean(
      TransitionItemRepository.class);

  @Override
  public void migrate(Context context) throws Exception {

    List<TransitionItem> transitionItems = new ArrayList<>();

    List<TransitionItem> equityTransitionItems = transitionItemRepository.findTransitionItemByMandatoryFieldsContaining(
        MandatoryFieldsEnum.AboutCompany_equity);
    equityTransitionItems.forEach(transitionItem -> {
      transitionItem.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutCompany_equity);
      transitionItem.getMandatoryFields().add(MandatoryFieldsEnum.AboutDeal_netEquity);
    });
    transitionItems.addAll(equityTransitionItems);

    List<TransitionItem> totalAssetsTransitionItems = transitionItemRepository.findTransitionItemByMandatoryFieldsContaining(
        MandatoryFieldsEnum.AboutCompany_totalAssets);
    totalAssetsTransitionItems.forEach(transitionItem -> {
      transitionItem.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutCompany_totalAssets);
      transitionItem.getMandatoryFields().add(MandatoryFieldsEnum.AboutDeal_totalAssets);
    });
    transitionItems.addAll(totalAssetsTransitionItems);

    transitionItemRepository.saveAll(transitionItems);

  }

}
