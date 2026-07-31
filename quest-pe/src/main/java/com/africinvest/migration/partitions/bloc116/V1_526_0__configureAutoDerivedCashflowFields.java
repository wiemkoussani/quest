package com.africinvest.migration.partitions.bloc116;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.enumerations.AutoDerivationMode;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.migration.SpringUtility;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_526_0__configureAutoDerivedCashflowFields extends BaseJavaMigration {


  public static final Map<String, String> sourceFieldByFieldKey =
      Map.of(
          "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_PERCEIVED", "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_COMMITTED",
          "CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE_EXITED", "CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE_EXIT_COMMITTED",
          "CASHFLOW.CASHFLOW_DIALOG.TRANSACTION_FEE_PERCEIVED", "CASHFLOW.CASHFLOW_DIALOG.TRANSACTION_FEE_DUE",
          "CASHFLOW.CASHFLOW_DIALOG.DIVIDENDS_PERCEIVED", "CASHFLOW.CASHFLOW_DIALOG.DIVIDENDS_DUE",
          "CCASHFLOW.CASHFLOW_DIALOG.BOARD_ALLOWANCE_FEE_PERCEIVED", "CASHFLOW.CASHFLOW_DIALOG.BOARD_ALLOWANCE_FEE_DUE"

      );

  public static final Map<String, String> transactionNatureByFieldKey =
      Map.of(
          "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_PERCEIVED", "Exit of Shares Committed - ACTIONS",
          "CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE_EXITED", "Exit of Shares Committed - ACTIONS",
          "CASHFLOW.CASHFLOW_DIALOG.TRANSACTION_FEE_PERCEIVED", "Proceeds - ACTIONS",
          "CASHFLOW.CASHFLOW_DIALOG.DIVIDENDS_PERCEIVED", "Proceeds - ACTIONS",
          "CASHFLOW.CASHFLOW_DIALOG.BOARD_ALLOWANCE_FEE_PERCEIVED", "Proceeds - ACTIONS"

      );
  private final InvestementCashflowTypeRepository investementCashflowTypeRepository = SpringUtility.getBean(
      InvestementCashflowTypeRepository.class);
  private CashflowFieldsRepository cashflowFieldsRepository = SpringUtility.getBean(CashflowFieldsRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    List<CashflowFields> cashflowFieldsToSaveList = new ArrayList<>();
    List<CashflowFields> cashflowFieldsList = cashflowFieldsRepository.findAll();
    Map<String, CashflowFields> cashflowFieldsMap = new HashMap<>();
    cashflowFieldsList.forEach(cashflowFields -> {
      cashflowFieldsMap.put(cashflowFields.getLabelKey(), cashflowFields);
    });

    //Transaction Natures
    Map<String, InvestementCashflowType> typesByCode = investementCashflowTypeRepository
        .findByCodes(transactionNatureByFieldKey.values().stream().toList())
        .stream().collect(Collectors.toMap(InvestementCashflowType::getCode, Function.identity()));

    cashflowFieldsList.forEach(cashflowFields -> {
      if (cashflowFields.getLabelKey()!=null && sourceFieldByFieldKey.containsKey(cashflowFields.getLabelKey())) {
        String sourceKey = sourceFieldByFieldKey.get(cashflowFields.getLabelKey());
        String transactionCode = transactionNatureByFieldKey.get(cashflowFields.getLabelKey());

        cashflowFields.setAutoDerived(true);
        if (cashflowFieldsMap.containsKey(sourceKey)) {
          cashflowFields.setAutoDerivedSourceField(cashflowFieldsMap.get(sourceKey));

        }
        cashflowFields.setAutoDerivationMode(AutoDerivationMode.LAST_TRANSACTION_NATURE);
        if (typesByCode.containsKey(transactionCode)) {
          cashflowFields.setAutoDerivedTransactionNature(typesByCode.get(transactionCode));
        }
        cashflowFields.setDerivedValueFromTheSameInstrument(true);

        if (cashflowFields.getAutoDerivedSourceField() != null && cashflowFields.getAutoDerivedTransactionNature() != null) {
          cashflowFieldsToSaveList.add(cashflowFields);
        }
      }
    });
    cashflowFieldsRepository.saveAll(cashflowFieldsToSaveList);


  }


}
