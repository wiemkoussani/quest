package com.africinvest.migration.partitions.bloc5_1;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.workflow.ProcessMandatoryFieldsDefinition;
import com.africinvest.erp.domain.workflow.TransitionItem;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.workflow.ProcessMandatoryFieldsDefinitionRepository;
import com.africinvest.erp.repository.workflow.TransitionItemRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_52_0__changeCountriesOfOperationFromAboutCompanyToAboutDeal extends
    BaseJavaMigration {

  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);
  private final ProcessMandatoryFieldsDefinitionRepository processMandatoryFieldsDefinitionRepository
      = SpringUtility.getBean(ProcessMandatoryFieldsDefinitionRepository.class);
  private final TransitionItemRepository transitionItemRepository = SpringUtility.getBean(
      TransitionItemRepository.class);


  @Override
  public void migrate(Context context) throws Exception {

    List<OverviewFields> overviewFieldsList = overviewFieldsRepository.findOverviewFieldsByMandatoryFieldsEnum(
        MandatoryFieldsEnum.AboutCompany_countriesOfOperations);
    overviewFieldsList.stream().forEach(overviewFields -> overviewFields.setMandatoryFieldsEnum(
        MandatoryFieldsEnum.AboutDeal_countriesOfOperations));
    overviewFieldsRepository.saveAll(overviewFieldsList);

    List<ProcessMandatoryFieldsDefinition> processMandatoryFieldsDefinitions =
        processMandatoryFieldsDefinitionRepository.findProcessMandatoryFieldsDefinitionByMandatoryFieldsContaining(
            MandatoryFieldsEnum.AboutCompany_countriesOfOperations);

    processMandatoryFieldsDefinitions.stream().forEach(processMandatoryFieldsDefinition -> {
      processMandatoryFieldsDefinition.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutCompany_countriesOfOperations);
      processMandatoryFieldsDefinition.getMandatoryFields()
          .add(MandatoryFieldsEnum.AboutDeal_countriesOfOperations);

    });
    processMandatoryFieldsDefinitionRepository.saveAll(processMandatoryFieldsDefinitions);

    List<TransitionItem> transitionItems =
        transitionItemRepository.findTransitionItemByMandatoryFieldsContaining(
            MandatoryFieldsEnum.AboutCompany_countriesOfOperations);

    transitionItems.stream().forEach(transitionItem -> {
      transitionItem.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutCompany_countriesOfOperations);
      transitionItem.getMandatoryFields()
          .add(MandatoryFieldsEnum.AboutDeal_countriesOfOperations);

    });
    transitionItemRepository.saveAll(transitionItems);

  }


}
