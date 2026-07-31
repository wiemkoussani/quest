package com.africinvest.migration.partitions.bloc10_2;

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

public class V1_109_0__updateSectorsRelatedMandatoryFieldsEnumWithTransionItemsAndProcessMandatoryFields extends
    BaseJavaMigration {


  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);
  private final TransitionItemRepository transitionItemRepository = SpringUtility.getBean(
      TransitionItemRepository.class);

  private final ProcessMandatoryFieldsDefinitionRepository processMandatoryFieldsDefinitionRepository = SpringUtility.getBean(
      ProcessMandatoryFieldsDefinitionRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    OverviewFields treeSector = overviewFieldsRepository.findByLabel(
        "Sector (GICS)");
    treeSector.setMandatoryFieldsEnum(
        MandatoryFieldsEnum.AboutCompany_treeSectors);
    overviewFieldsRepository.save(treeSector);

    OverviewFields dropDownSector = overviewFieldsRepository.findByLabel(
        "Sector");
    dropDownSector.setMandatoryFieldsEnum(
        MandatoryFieldsEnum.AboutCompany_dropDownSectors);
    overviewFieldsRepository.save(dropDownSector);

//*** update transition items ***//

    List<TransitionItem> treeSectors = transitionItemRepository.findTransitionItemByMandatoryFieldsContaining(
        MandatoryFieldsEnum.AboutCompany_sectors);
    treeSectors.forEach(transitionItem -> {
      transitionItem.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutCompany_sectors);
      transitionItem.getMandatoryFields().add(MandatoryFieldsEnum.AboutCompany_treeSectors);
    });
    transitionItemRepository.saveAll(treeSectors);

    List<ProcessMandatoryFieldsDefinition> processMandatoryFieldsDefinitions = processMandatoryFieldsDefinitionRepository.findProcessMandatoryFieldsDefinitionByMandatoryFieldsContaining(
        MandatoryFieldsEnum.AboutCompany_sectors);
    processMandatoryFieldsDefinitions.forEach(processMandatoryFieldsDefinition -> {
      processMandatoryFieldsDefinition.getMandatoryFields()
          .remove(MandatoryFieldsEnum.AboutCompany_sectors);
      processMandatoryFieldsDefinition.getMandatoryFields()
          .add(MandatoryFieldsEnum.AboutCompany_treeSectors);
    });
    processMandatoryFieldsDefinitionRepository.saveAll(processMandatoryFieldsDefinitions);

  }

}
