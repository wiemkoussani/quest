package com.africinvest.migration.partitions.bloc14;

import com.africinvest.erp.domain.workflow.ProcessMandatoryFieldsDefinition;
import com.africinvest.erp.domain.workflow.TransitionItem;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.workflow.ProcessMandatoryFieldsDefinitionRepository;
import com.africinvest.erp.repository.workflow.TransitionItemRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.core.env.Environment;

import java.util.List;

public class V1_132_0__updateSectorsRelatedMandatoryFieldsEnumWithTransitionItemsAndProcessMandatoryFields extends
    BaseJavaMigration {


  //  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
//      OverviewFieldsRepository.class);
  private final TransitionItemRepository transitionItemRepository = SpringUtility.getBean(
      TransitionItemRepository.class);

  private final ProcessMandatoryFieldsDefinitionRepository processMandatoryFieldsDefinitionRepository = SpringUtility.getBean(
      ProcessMandatoryFieldsDefinitionRepository.class);
  private final Environment env = SpringUtility.getBean(Environment.class);

  @Override
  public void migrate(Context context) throws Exception {
    /*** for iandp ***/

    if ("iandp".equals(env.getProperty("application.client"))) {

//      OverviewFields treeSector = overviewFieldsRepository.findByLabel(
//          "Sector (GICS)");
//      treeSector.setMandatoryFieldsEnum(
//          MandatoryFieldsEnum.AboutCompany_treeSectors);
//      overviewFieldsRepository.save(treeSector);
//
//      OverviewFields dropDownSector = overviewFieldsRepository.findByLabel(
//          "Sector");
//      dropDownSector.setMandatoryFieldsEnum(
//          MandatoryFieldsEnum.AboutCompany_dropDownSectors);
//      overviewFieldsRepository.save(dropDownSector);

//*** update transition items ***//

      List<TransitionItem> treeSectors = transitionItemRepository.findTransitionItemByMandatoryFieldsContaining(
          MandatoryFieldsEnum.AboutCompany_sectors);
      treeSectors.forEach(transitionItem -> {
        transitionItem.getMandatoryFields()
            .remove(MandatoryFieldsEnum.AboutCompany_sectors);
        transitionItem.getMandatoryFields().add(MandatoryFieldsEnum.AboutCompany_dropDownSectors);
      });
      transitionItemRepository.saveAll(treeSectors);

      List<ProcessMandatoryFieldsDefinition> processMandatoryFieldsDefinitions = processMandatoryFieldsDefinitionRepository.findProcessMandatoryFieldsDefinitionByMandatoryFieldsContaining(
          MandatoryFieldsEnum.AboutCompany_treeSectors);
      processMandatoryFieldsDefinitions.forEach(processMandatoryFieldsDefinition -> {
        processMandatoryFieldsDefinition.getMandatoryFields()
            .remove(MandatoryFieldsEnum.AboutCompany_treeSectors);
        processMandatoryFieldsDefinition.getMandatoryFields()
            .add(MandatoryFieldsEnum.AboutCompany_dropDownSectors);
      });
      processMandatoryFieldsDefinitionRepository.saveAll(processMandatoryFieldsDefinitions);

    }
  }
}
