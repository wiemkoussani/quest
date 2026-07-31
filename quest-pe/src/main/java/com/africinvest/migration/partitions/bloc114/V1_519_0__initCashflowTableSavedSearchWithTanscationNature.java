package com.africinvest.migration.partitions.bloc114;

import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.domain.savedSearch.SavedSearch;
import com.africinvest.erp.domain.shared.DynamicTableDetails;
import com.africinvest.erp.domain.shared.TableColumn;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.cashflow.CashflowConfigurationDto;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.ComponentIdentifierForVisibilityEnum;
import com.africinvest.erp.enumerations.SavedSearchTypeEnum;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.erp.repository.savedSearch.SavedSearchRepository;
import com.africinvest.erp.repository.shared.dynamicTable.DynamicTableColumnRepository;
import com.africinvest.erp.repository.shared.dynamicTable.TableColumnRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Parameter.ICashFlowParameterService;
import com.africinvest.migration.SpringUtility;
import jakarta.transaction.Transactional;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_519_0__initCashflowTableSavedSearchWithTanscationNature extends BaseJavaMigration {


  private final InvestementCashflowTypeRepository investementCashflowTypeRepository = SpringUtility.getBean(
      InvestementCashflowTypeRepository.class);
  private final ICashFlowParameterService cashFlowParameterService = SpringUtility.getBean(ICashFlowParameterService.class);
  List<String> defaultColumns = Arrays.asList("company", "description", "instrument", "transactionNature", "date", "fundName");
  List<String> labelsToBeDeleted = new ArrayList<>(Arrays.asList("Proceeds - ACTIONS", "Proceeds Perceived - ACTIONS"));
  List<String> labelsToBeAdded = Arrays.asList("Soft Commitment - ACTION", "Capital Call - ACTION", "Hard Commitment - ACTION",
      "Subscription - ACTIONS",
      "Payment - ACTIONS", "Exit of Shares Committed - ACTIONS", "Exit of Shares Perceived - ACTIONS", "Current Proceeds Due - ACTIONS",
      "Current Proceeds Perceived - ACTIONS", "Distribution - ACTIONS");
  private DynamicTableColumnRepository dynamicTableColumnRepository = SpringUtility.getBean(DynamicTableColumnRepository.class);
  private TableColumnRepository tableColumnRepository = SpringUtility.getBean(TableColumnRepository.class);
  private SavedSearchRepository savedSearchRepository = SpringUtility.getBean(SavedSearchRepository.class);
  private AIUserRepository aiUserRepository = SpringUtility.getBean(AIUserRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    labelsToBeDeleted.addAll(labelsToBeAdded);

    Map<String, List<String>> transactionTemplates = new LinkedHashMap<>();
    CashflowConfigurationDto cashFlowParametersConfigurations = cashFlowParameterService.getCashflowParametersConfigurationByInstrumentType(
        null, "ALL");
    getTransactionTemplatesFromCashFlowParametersConfiguration(transactionTemplates, cashFlowParametersConfigurations);

    //Transaction Natures
    Map<String, InvestementCashflowType> typesByCode = investementCashflowTypeRepository
        .findByCodes(transactionTemplates.keySet().stream().toList())
        .stream().collect(Collectors.toMap(InvestementCashflowType::getCode, Function.identity()));

    savedSearchRepository.deleteAllBySavedSearchNameIn(labelsToBeDeleted);
    dynamicTableColumnRepository.findAllByLabelInAndDynamicTableEnum(labelsToBeDeleted,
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
      savedSearches.add(generateSavedSearch(tableDetails, typesByCode));
    });
    savedSearchRepository.saveAll(savedSearches);

  }

  private void getTransactionTemplatesFromCashFlowParametersConfiguration(Map<String, List<String>> transactionTemplates,
      CashflowConfigurationDto cashFlowParametersConfigurations) {

    cashFlowParametersConfigurations.getInvestementCashflowTypeDtos().stream().forEach(transactionNature -> {
      if (labelsToBeAdded.contains(transactionNature.getCode())) {
        transactionTemplates.put(transactionNature.getCode(), new ArrayList<>());
      }


    });
    cashFlowParametersConfigurations.getCashflowFieldsConfiguration().stream().forEach(cashflowFields -> {

      cashflowFields.getTransactionNatureParameters().stream().forEach(transactionNatureParameters -> {

        boolean displayed = transactionNatureParameters.isDisplayed();
        String code = transactionNatureParameters.getTransactionNature().getCode();

        if (displayed && transactionTemplates.containsKey(code)) {
          String label = cashflowFields.getLabel();
          CashflowFieldTypeEnum type = cashflowFields.getFieldType();
          addLabelToTransactionTemplates(transactionTemplates, code, label, type);
        }


      });

    });

  }

  private void addLabelToTransactionTemplates(Map<String, List<String>> transactionTemplates, String code, String label,
      CashflowFieldTypeEnum type) {

    String columnName = getColumnNameFromLabel(label);
    if (CashflowFieldTypeEnum.MULTICURRENCY.equals(type)) {
      String columnNameIc = columnName + "Ic";
      String columnNameFc = columnName + "Fc";
      String columnNameCc = columnName + "Cc";

      transactionTemplates.get(code).add(columnNameIc);
      transactionTemplates.get(code).add(columnNameFc);
      transactionTemplates.get(code).add(columnNameCc);

    } else {
      transactionTemplates.get(code).add(columnName);
    }


  }

  private String getColumnNameFromLabel(String label) {
    if (label == null || label.isBlank()) {
      return label;
    }

    String[] words = label.trim().split("[^A-Za-z0-9]+");

    if (words.length == 0) {
      return "";
    }

    StringBuilder result = new StringBuilder();

    result.append(words[0].substring(0, 1).toLowerCase())
        .append(words[0].substring(1));

    for (int i = 1; i < words.length; i++) {
      if (!words[i].isEmpty()) {
        result.append(Character.toUpperCase(words[i].charAt(0)))
            .append(words[i].substring(1));
      }
    }

    return result.toString();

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

  public SavedSearch generateSavedSearch(DynamicTableDetails dynamicTableDetails, Map<String, InvestementCashflowType> typesByCode) {
    SavedSearch savedSearch = new SavedSearch();
    savedSearch.setSavedSearchTypeEnum(SavedSearchTypeEnum.VALUATION);
    savedSearch.setSavedSearchName(dynamicTableDetails.getLabel());
    savedSearch.setOfUser(dynamicTableDetails.getUser());
    savedSearch.setSavedSearchContent(buildSavedSearchTemplate(dynamicTableDetails.getLabel(), dynamicTableDetails.getId(), typesByCode));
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

  public String buildSavedSearchTemplate(String label, Long id, Map<String, InvestementCashflowType> typesByCode) {
    InvestementCashflowType TransactionNature;
    String transactionNatureJson = "{}";
    if (typesByCode.containsKey(label)) {
      TransactionNature = typesByCode.get(label);
      transactionNatureJson = String.format("""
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
              """,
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

    return String.format("""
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
        """, transactionNatureJson, label, id, instrumentTypeJson);
  }


}
