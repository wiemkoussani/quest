package com.africinvest.migration.partitions.bloc10_1;

import com.africinvest.erp.domain.workflow.ProcessMandatoryFieldsDefinition;
import com.africinvest.erp.domain.workflow.TransitionItem;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.workflow.ProcessMandatoryFieldsDefinitionRepository;
import com.africinvest.erp.repository.workflow.TransitionItemRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_106_0__updatetransitionItemsAndProcessMandatoryFieldsDefinitionWithAsOfDateMandatoryFields extends
    BaseJavaMigration {

  private final TransitionItemRepository transitionItemRepository = SpringUtility.getBean(
      TransitionItemRepository.class);

  private final ProcessMandatoryFieldsDefinitionRepository processMandatoryFieldsDefinitionRepository = SpringUtility.getBean(
      ProcessMandatoryFieldsDefinitionRepository.class);


  @Override
  public void migrate(Context context) throws Exception {

    List<TransitionItem> asOfDatTransitionItems = transitionItemRepository.findTransitionItemByMandatoryFieldsContaining(
        MandatoryFieldsEnum.AboutDeal_asOfDate);
    asOfDatTransitionItems.forEach(transitionItem -> {
      transitionItem.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutDeal_asOfDate);
      transitionItem.getMandatoryFields().add(MandatoryFieldsEnum.AboutCompany_asOfYear);
    });
    transitionItemRepository.saveAll(asOfDatTransitionItems);

    List<ProcessMandatoryFieldsDefinition> processMandatoryFieldsDefinitions = processMandatoryFieldsDefinitionRepository.findProcessMandatoryFieldsDefinitionByMandatoryFieldsContaining(
        MandatoryFieldsEnum.AboutDeal_asOfDate);
    processMandatoryFieldsDefinitions.forEach(processMandatoryFieldsDefinition -> {
      processMandatoryFieldsDefinition.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutDeal_asOfDate);
      processMandatoryFieldsDefinition.getMandatoryFields()
          .add(MandatoryFieldsEnum.AboutCompany_asOfYear);
    });
    processMandatoryFieldsDefinitionRepository.saveAll(processMandatoryFieldsDefinitions);
  }

}
