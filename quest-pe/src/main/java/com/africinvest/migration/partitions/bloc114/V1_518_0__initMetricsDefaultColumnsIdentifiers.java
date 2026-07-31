package com.africinvest.migration.partitions.bloc114;

import com.africinvest.erp.domain.shared.DynamicTableDetails;
import com.africinvest.erp.domain.shared.TableColumn;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.ComponentIdentifierForVisibilityEnum;
import com.africinvest.erp.repository.shared.dynamicTable.DynamicTableColumnRepository;
import com.africinvest.erp.repository.shared.dynamicTable.TableColumnRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class V1_518_0__initMetricsDefaultColumnsIdentifiers extends BaseJavaMigration {

  private DynamicTableColumnRepository dynamicTableColumnRepository = SpringUtility.getBean(DynamicTableColumnRepository.class);
  private TableColumnRepository tableColumnRepository = SpringUtility.getBean(TableColumnRepository.class);
  private AIUserRepository aiUserRepository = SpringUtility.getBean(AIUserRepository.class);
  List<String> defaultColumns = new ArrayList<>(
      Arrays.asList(
          "company",
          "category",
          "period",
          "template",
          "document")
  );


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    this.createUserMainConfigs();
  }

  public void createUserMainConfigs() {
      dynamicTableColumnRepository.findAllByDynamicTableEnumAndMainConfigTrue(ComponentIdentifierForVisibilityEnum.PORTFOLIO_METRICS).forEach(
              dynamicTableDetails -> {
                  tableColumnRepository.deleteAll(dynamicTableDetails.getTableColumns());
                  dynamicTableColumnRepository.delete(dynamicTableDetails);
              }
      );
    List<AIUser> aiUsers = aiUserRepository.findAll();
    aiUsers.forEach(aiUser -> generateMainConfig(aiUser));
  }

  public void generateMainConfig(AIUser aiUser) {
    DynamicTableDetails tableDetails = new DynamicTableDetails();
    List<TableColumn> tableColumns = new ArrayList<>();
    defaultColumns.forEach(column -> {
      TableColumn tableColumn = new TableColumn();
      tableColumn.setTemplate(column);
      tableColumn.setInvisible(false);
      tableColumns.add(tableColumn);
    });
    tableDetails.setTableColumns(tableColumnRepository.saveAll(tableColumns));
    tableDetails.setLabel(null);
    tableDetails.setMainConfig(true);
    tableDetails.setDynamicTableEnum(ComponentIdentifierForVisibilityEnum.PORTFOLIO_METRICS);
    tableDetails.setUser(aiUser);
    dynamicTableColumnRepository.save(tableDetails);

  }

}
