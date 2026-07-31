package com.africinvest.migration.partitions.bloc116;

import com.africinvest.erp.domain.shared.DynamicTableDetails;
import com.africinvest.erp.domain.shared.TableColumn;
import com.africinvest.erp.enumerations.ComponentIdentifierForVisibilityEnum;
import com.africinvest.erp.repository.shared.dynamicTable.DynamicTableColumnRepository;
import com.africinvest.erp.repository.shared.dynamicTable.TableColumnRepository;
import com.africinvest.migration.SpringUtility;
import jakarta.transaction.Transactional;
import java.util.*;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_525_0__initCashflowTableSavedSearchAndDynamicTableDetails extends BaseJavaMigration {


  List<String> missingDefaultColumns = Arrays.asList("subFund", "committee", "sector", "scope");
  List<String> transactionTemplates = Arrays.asList("Soft Commitment - ACTION", "Capital Call - ACTION", "Hard Commitment - ACTION",
      "Subscription - ACTIONS",
      "Payment - ACTIONS", "Exit of Shares Committed - ACTIONS", "Exit of Shares Perceived - ACTIONS", "Current Proceeds Due - ACTIONS",
      "Current Proceeds Perceived - ACTIONS", "Distribution - ACTIONS", "Proceeds - ACTIONS", "Proceeds Perceived - ACTIONS");
  private DynamicTableColumnRepository dynamicTableColumnRepository = SpringUtility.getBean(DynamicTableColumnRepository.class);
  private TableColumnRepository tableColumnRepository = SpringUtility.getBean(TableColumnRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    List<DynamicTableDetails> dynamicTableDetailsToSave = new ArrayList<>();
    dynamicTableColumnRepository.findAllByLabelInAndDynamicTableEnum(transactionTemplates,
        ComponentIdentifierForVisibilityEnum.CASHFLOW).forEach(
        dynamicTableDetails -> addMissingDefaultColumnsIfNotExist(dynamicTableDetails, dynamicTableDetailsToSave)
    );
    dynamicTableColumnRepository.findAllByDynamicTableEnumAndMainConfigTrue(ComponentIdentifierForVisibilityEnum.CASHFLOW).forEach(
        dynamicTableDetails -> addMissingDefaultColumnsIfNotExist(dynamicTableDetails, dynamicTableDetailsToSave)
    );
    dynamicTableColumnRepository.saveAll(dynamicTableDetailsToSave);

  }


  public void addMissingDefaultColumnsIfNotExist(DynamicTableDetails config, List<DynamicTableDetails> dynamicTableDetailsToSave) {
    Map<String, TableColumn> alreadyExistTableColumns = new HashMap<>();
    boolean reSave = false;
    config.getTableColumns().forEach(tableColumn -> alreadyExistTableColumns.put(tableColumn.getTemplate(), tableColumn));
    for (String template : missingDefaultColumns) {
      if (!alreadyExistTableColumns.containsKey(template)) {
        reSave = true;
        TableColumn tableColumn = new TableColumn();
        tableColumn.setTemplate(template);
        tableColumn.setInvisible(false);
        config.getTableColumns().add(tableColumn);
        tableColumnRepository.save(tableColumn);
      } else if (alreadyExistTableColumns.containsKey(template) && alreadyExistTableColumns.get(template).isInvisible()) {
        reSave = true;
        TableColumn tableColumn = alreadyExistTableColumns.get(template);
        tableColumn.setInvisible(false);
        tableColumnRepository.save(tableColumn);

      }
    }
    if (reSave) {
      dynamicTableDetailsToSave.add(config);
    }
  }

}
