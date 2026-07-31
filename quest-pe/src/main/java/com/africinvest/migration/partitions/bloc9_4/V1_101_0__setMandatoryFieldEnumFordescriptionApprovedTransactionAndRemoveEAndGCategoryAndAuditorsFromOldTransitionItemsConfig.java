package com.africinvest.migration.partitions.bloc9_4;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.workflow.TransitionItem;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.workflow.TransitionItemRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_101_0__setMandatoryFieldEnumFordescriptionApprovedTransactionAndRemoveEAndGCategoryAndAuditorsFromOldTransitionItemsConfig extends
    BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);
  private final TransitionItemRepository transitionItemRepository = SpringUtility.getBean(
      TransitionItemRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    OverviewFields approvedTransaction = overviewFieldsRepository.findByLabel(
        "Approved transaction");
    approvedTransaction.setMandatoryFieldsEnum(
        MandatoryFieldsEnum.AboutDeal_descriptionApprovedTransaction);
    overviewFieldsRepository.save(approvedTransaction);

    List<TransitionItem> transitionItems = new ArrayList<>();
    List<TransitionItem> eAndgCategoryTransitionItems = transitionItemRepository.findTransitionItemByMandatoryFieldsContaining(
        MandatoryFieldsEnum.AboutCompany_eAndgCategory);
    eAndgCategoryTransitionItems.forEach(transitionItem -> {
      transitionItem.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutCompany_eAndgCategory);
    });
    transitionItems.addAll(eAndgCategoryTransitionItems);

    List<TransitionItem> auditorsTransitionItems = transitionItemRepository.findTransitionItemByMandatoryFieldsContaining(
        MandatoryFieldsEnum.AboutCompany_auditors);
    auditorsTransitionItems.forEach(transitionItem -> {
      transitionItem.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutCompany_auditors);
    });
    transitionItems.addAll(auditorsTransitionItems);

    transitionItemRepository.saveAll(transitionItems);
  }


}
