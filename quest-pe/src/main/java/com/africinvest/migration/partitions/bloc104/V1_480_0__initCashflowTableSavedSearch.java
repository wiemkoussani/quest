package com.africinvest.migration.partitions.bloc104;

import com.africinvest.erp.domain.savedSearch.SavedSearch;
import com.africinvest.erp.domain.shared.DynamicTableDetails;
import com.africinvest.erp.domain.shared.TableColumn;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.ComponentIdentifierForVisibilityEnum;
import com.africinvest.erp.enumerations.SavedSearchTypeEnum;
import com.africinvest.erp.repository.savedSearch.SavedSearchRepository;
import com.africinvest.erp.repository.shared.dynamicTable.DynamicTableColumnRepository;
import com.africinvest.erp.repository.shared.dynamicTable.TableColumnRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.migration.SpringUtility;
import java.util.*;
import jakarta.transaction.Transactional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_480_0__initCashflowTableSavedSearch extends BaseJavaMigration {


  List<String> defaultColumns = Arrays.asList("company", "description", "transactionNature", "date", "fundName");
  private DynamicTableColumnRepository dynamicTableColumnRepository = SpringUtility.getBean(DynamicTableColumnRepository.class);
  private TableColumnRepository tableColumnRepository = SpringUtility.getBean(TableColumnRepository.class);
  private SavedSearchRepository savedSearchRepository = SpringUtility.getBean(SavedSearchRepository.class);
  private AIUserRepository aiUserRepository = SpringUtility.getBean(AIUserRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    Map<String, List<String>> transactionTemplates = new LinkedHashMap<>();
    transactionTemplates.put("Soft Commitment - ACTION", Arrays.asList(
        "softAmountCommittedIC",
        "softAmountCommittedFC",
        "softAmountCommittedCC"
    ));
    transactionTemplates.put("Capital Call - ACTION", Arrays.asList(
        "capitalCallNumber",
        "dueDateCapitalCall",
        "amountCalledIC",
        "amountCalledFC",
        "amountCalledCC"
    ));
    transactionTemplates.put("Hard Commitment - ACTION", Arrays.asList(
        "hardAmountCommittedIC",
        "hardAmountCommittedFC",
        "hardAmountCommittedCC"
    ));
    transactionTemplates.put("Subscription - ACTIONS", Arrays.asList(
        "acquiredQuantity",
        "totalValuePerShare",
        "totalValueOfSharesIC",
        "totalValueOfSharesFC",
        "totalValueOfSharesCC"
    ));
    transactionTemplates.put("Payment - ACTIONS", Arrays.asList(
        "disbursedQuantity",
        "unitPrice",
        "totalValuePerShare",
        "shareNumber",
        "totalAcquisitionFeesIC",
        "totalAcquisitionFeesFC",
        "totalAcquisitionFeesCC",
        "totalNominalAcquiredIC",
        "totalNominalAcquiredFC",
        "totalNominalAcquiredCC",
        "amountDisbursedIC",
        "amountDisbursedFC",
        "amountDisbursedCC"
    ));
    transactionTemplates.put("Exit of Shares Committed - ACTIONS", Arrays.asList(
        "calculationMethod",
        "unitPrice",
        "totalValuePerShare",
        "quantityOfSharesExitedCommitted",
        "totalValuePerShareExitCommitted",
        "totalValueOfSharesExitedCommittedIC",
        "totalValueOfSharesExitedCommittedFC",
        "totalValueOfSharesExitedCommittedCC",
        "totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethodIC",
        "totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethodFC",
        "totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethodCC",
        "totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethodIC",
        "totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethodFC",
        "totalCapitalGainOrLossOnSharesExitedCommittedWeightedAverageCostMethodCC",
        "averageAcquisitionValuePerSharePaid"
    ));
    transactionTemplates.put("Exit of Shares Perceived - ACTIONS", Arrays.asList(
        "calculationMethod",
        "unitPrice",
        "totalValuePerShare",
        "totalValuePerShareExited",
        "quantityOfSharesExitedPerceived",
        "totalValueOfSharesExitedPerceivedIC",
        "totalValueOfSharesExitedPerceivedFC",
        "totalValueOfSharesExitedPerceivedCC",
        "totalNominalValueOfSharesExitedPerceivedIC",
        "totalNominalValueOfSharesExitedPerceivedFC",
        "totalNominalValueOfSharesExitedPerceivedCC",
        "totalPremiumValueOfSharesExitedPerceivedIC",
        "totalPremiumValueOfSharesExitedPerceivedFC",
        "totalPremiumValueOfSharesExitedPerceivedCC",
        "totalCapitalGainOrLossBasedOnTheTransactionBasedMethodIC",
        "totalCapitalGainOrLossBasedOnTheTransactionBasedMethodFC",
        "totalCapitalGainOrLossBasedOnTheTransactionBasedMethodCC",
        "totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethodIC",
        "totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethodFC",
        "totalCapitalGainOrLossBasedOnTheWeightedAverageCostMethodCC",
         "averageAcquisitionValuePerSharePaid"
    ));

    transactionTemplates.put("Proceeds - ACTIONS", Arrays.asList(
    "totalCapitalGainOrLossOnSharesExitedDueIC",
     "totalCapitalGainOrLossOnSharesExitedDueFC",
     "totalCapitalGainOrLossOnSharesExitedDueCC",
     "transactionFeeDueIC",
     "transactionFeeDueFC",
     "transactionFeeDueCC",
     "dividendsDueIC",
     "dividendsDueFC",
     "dividendsDueCC",
     "boardAllowanceFeeDueIC",
     "boardAllowanceFeeDueFC",
     "boardAllowanceFeeDueCC"

    ));
    transactionTemplates.put("Proceeds Perceived - ACTIONS", Arrays.asList(
            "totalCapitalGainOrLossOnSharesExitedReceivedIC",
            "totalCapitalGainOrLossOnSharesExitedReceivedFC",
            "totalCapitalGainOrLossOnSharesExitedReceivedCC",
            "transactionFeePerceivedIC",
            "transactionFeePerceivedFC",
            "transactionFeePerceivedCC",
            "dividendsPerceivedIC",
            "dividendsPerceivedFC",
            "dividendsPerceivedCC",
            "boardAllowanceFeePerceivedIC",
            "boardAllowanceFeePerceivedFC",
            "boardAllowanceFeePerceivedCC"
    ));
    savedSearchRepository.deleteAllBySavedSearchNameIn(transactionTemplates.keySet());
    dynamicTableColumnRepository.findAllByLabelInAndDynamicTableEnum(transactionTemplates.keySet(),
        ComponentIdentifierForVisibilityEnum.CASHFLOW).forEach(
        dynamicTableDetails -> {
          tableColumnRepository.deleteAll(dynamicTableDetails.getTableColumns());
          dynamicTableColumnRepository.delete(dynamicTableDetails);
        }
    );
    dynamicTableColumnRepository.findAllByDynamicTableEnumAndMainConfigTrue(ComponentIdentifierForVisibilityEnum.CASHFLOW).forEach(
        dynamicTableDetails -> {
          tableColumnRepository.deleteAll(dynamicTableDetails.getTableColumns());
          dynamicTableColumnRepository.delete(dynamicTableDetails);
        }
    );

    List<AIUser> aiUsers = aiUserRepository.findAll();
    aiUsers.forEach(aiUser -> generateMainConfig(aiUser));

    List<DynamicTableDetails> dynamicTableDetails = new ArrayList<>();
    List<DynamicTableDetails> finalDynamicTableDetails = dynamicTableDetails;
    aiUsers.forEach(aiUser -> {
      finalDynamicTableDetails.addAll(createUserConfigs(transactionTemplates, aiUser));
    });
    dynamicTableDetails = dynamicTableColumnRepository.saveAll(dynamicTableDetails);
    List<SavedSearch> savedSearches = new ArrayList<>();
    dynamicTableDetails.forEach(tableDetails -> {
      savedSearches.add(generateSavedSearch(tableDetails));
    });
    savedSearchRepository.saveAll(savedSearches);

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
    tableDetails.setDynamicTableEnum(ComponentIdentifierForVisibilityEnum.CASHFLOW);
    tableDetails.setUser(aiUser);
    dynamicTableColumnRepository.save(tableDetails);

  }

  public SavedSearch generateSavedSearch(DynamicTableDetails dynamicTableDetails) {
    SavedSearch savedSearch = new SavedSearch();
    savedSearch.setSavedSearchTypeEnum(SavedSearchTypeEnum.VALUATION);
    savedSearch.setSavedSearchName(dynamicTableDetails.getLabel());
    savedSearch.setOfUser(dynamicTableDetails.getUser());
    savedSearch.setSavedSearchContent(buildSavedSearchTemplate(dynamicTableDetails.getLabel(), dynamicTableDetails.getId()));
    return savedSearch;

  }

  public List<DynamicTableDetails> createUserConfigs(Map<String, List<String>> transactionTemplates, AIUser aiUser) {
    List<DynamicTableDetails> dynamicTableDetails = new ArrayList<>();
    transactionTemplates.forEach((label, visibleColumns) -> {
      dynamicTableDetails.add(createConfig(label, visibleColumns, aiUser));
    });
    return dynamicTableDetails;
  }


  public DynamicTableDetails createConfig(String label, List<String> visibleColumns, AIUser aiUser) {
    DynamicTableDetails tableDetails = new DynamicTableDetails();
    List<TableColumn> tableColumns = new ArrayList<>();
    ArrayList<String> columns = new ArrayList<>();
    columns.addAll(visibleColumns);
    columns.addAll(defaultColumns);
    columns.forEach(column -> {
      TableColumn tableColumn = new TableColumn();
      tableColumn.setTemplate(column);
      tableColumn.setInvisible(false);
      tableColumns.add(tableColumn);
    });
    tableDetails.setTableColumns(tableColumnRepository.saveAll(tableColumns));
    tableDetails.setLabel(label);
    tableDetails.setMainConfig(false);
    tableDetails.setDynamicTableEnum(ComponentIdentifierForVisibilityEnum.CASHFLOW);
    tableDetails.setUser(aiUser);
    return tableDetails;
  }

  public String buildSavedSearchTemplate(String label, Long id) {
    return """
        {
          "companies": [],
          "endDate": null,
          "fund": [],
          "startDate": null,
          "transactionNature": [],
          "lastValuation": false,
          "valuationOnly": false,
          "includeValuation": false,
          "visibilityConfig": {
            "label": "%s",
            "dynamicTableEnum": "CASHFLOW",
            "tableColumns": [],
            "mainConfig": false,
            "id": %d
          },
          "instrumentType": [],
          "instruments": []
        }
        """.formatted(label, id);
  }


}
