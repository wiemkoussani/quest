package com.africinvest.migration.partitions.bloc105;

import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.domain.savedSearch.SavedSearch;
import com.africinvest.erp.domain.shared.DynamicTableDetails;
import com.africinvest.erp.domain.shared.TableColumn;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.ComponentIdentifierForVisibilityEnum;
import com.africinvest.erp.enumerations.SavedSearchTypeEnum;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.erp.repository.savedSearch.SavedSearchRepository;
import com.africinvest.erp.repository.shared.dynamicTable.DynamicTableColumnRepository;
import com.africinvest.erp.repository.shared.dynamicTable.TableColumnRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class V1_483_0__initCashflowTableSavedSearchWithTanscationNature extends BaseJavaMigration {


  List<String> defaultColumns = Arrays.asList("company", "description","instrument", "transactionNature", "date", "fundName");
  private DynamicTableColumnRepository dynamicTableColumnRepository = SpringUtility.getBean(DynamicTableColumnRepository.class);
  private TableColumnRepository tableColumnRepository = SpringUtility.getBean(TableColumnRepository.class);
  private SavedSearchRepository savedSearchRepository = SpringUtility.getBean(SavedSearchRepository.class);
  private AIUserRepository aiUserRepository = SpringUtility.getBean(AIUserRepository.class);
  private final InvestementCashflowTypeRepository investementCashflowTypeRepository = SpringUtility.getBean(
          InvestementCashflowTypeRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    //Transaction Natures
    Map<String, InvestementCashflowType> typesByCode = investementCashflowTypeRepository
            .findByCodes(
                    List.of("Soft Commitment - ACTION","Capital Call - ACTION","Hard Commitment - ACTION",
                            "Subscription - ACTIONS","Payment - ACTIONS","Exit of Shares Committed - ACTIONS",
                            "Exit of Shares Perceived - ACTIONS","Proceeds - ACTIONS","Proceeds Perceived - ACTIONS"))
            .stream().collect(Collectors.toMap(InvestementCashflowType::getCode, Function.identity()));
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
      savedSearches.add(generateSavedSearch(tableDetails,typesByCode));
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

  public SavedSearch generateSavedSearch(DynamicTableDetails dynamicTableDetails,Map<String, InvestementCashflowType> typesByCode) {
    SavedSearch savedSearch = new SavedSearch();
    savedSearch.setSavedSearchTypeEnum(SavedSearchTypeEnum.VALUATION);
    savedSearch.setSavedSearchName(dynamicTableDetails.getLabel());
    savedSearch.setOfUser(dynamicTableDetails.getUser());
    savedSearch.setSavedSearchContent(buildSavedSearchTemplate(dynamicTableDetails.getLabel(), dynamicTableDetails.getId(),typesByCode));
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

  public String buildSavedSearchTemplate(String label, Long id,Map<String, InvestementCashflowType> typesByCode) {
    InvestementCashflowType TransactionNature ;
    String transactionNatureJson = "{}";
    if (typesByCode.containsKey(label)) {
      TransactionNature = typesByCode.get(label);
      transactionNatureJson = """
    {
      "id": %d,
      "code": "%s",
      "label": "%s",
      "description": "%s",
      "active": %b,
      "instrumentCategory": "%s",
      "instrumentType": "%s",
      "sign": %d,
      "type": "%s",
      "sortRank": %d,
      "defaultValue": %b
    }
    """.formatted(
          TransactionNature.getId(),
          TransactionNature.getCode(),
          TransactionNature.getCode(), // label = code
          TransactionNature.getDescription(),
          TransactionNature.isActive(),
          TransactionNature.getInstrument() != null ? TransactionNature.getInstrument().name() : null,
          TransactionNature.getInstrumentType() != null ? TransactionNature.getInstrumentType().name() : null,
          TransactionNature.getSign() != null ? TransactionNature.getSign() : 0,
          TransactionNature.getType() != null ? TransactionNature.getType().name() : null,
          TransactionNature.getSortRank() != null ? TransactionNature.getSortRank() : 0,
          TransactionNature.isDefaultValue()
      );

    }
    String instrumentTypeJson = """
  {
    "value": "ACTION",
    "label": "Action"
  }
""";

    return """
        {
          "companies": [],
          "endDate": null,
          "fund": [],
          "startDate": null,
          "transactionNature": [%s],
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
          "instrumentType": [%s],
          "instruments": []
        }
        """.formatted(transactionNatureJson, label, id, instrumentTypeJson);
  }


}
