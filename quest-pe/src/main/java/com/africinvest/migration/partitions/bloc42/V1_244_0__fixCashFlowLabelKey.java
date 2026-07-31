package com.africinvest.migration.partitions.bloc42;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_244_0__fixCashFlowLabelKey extends BaseJavaMigration {

  private final CashflowFieldsRepository cashflowFieldsRepository = SpringUtility.getBean(
      CashflowFieldsRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    changeCashflowLabelKey("CASHFLOW_DIALOG.BALANCE_LOAN", "CASHFLOW.CASHFLOW_DIALOG.BALANCE_LOAN");
    changeCashflowLabelKey("CASHFLOW_DIALOG.NUMBER_OF_CB", "CASHFLOW.CASHFLOW_DIALOG.NUMBER_OF_CB");
    changeCashflowLabelKey("CASHFLOW_DIALOG.PRICE_PER_CB", "CASHFLOW.CASHFLOW_DIALOG.PRICE_PER_CB");
  }

  public void changeCashflowLabelKey(String oldLabel, String newLabel) {
    CashflowFields cashflowFields = cashflowFieldsRepository.findByLabelKey(oldLabel);
    if (cashflowFields == null) {
      return;
    }
    cashflowFields.setLabelKey(newLabel);
    cashflowFieldsRepository.save(cashflowFields);
  }
}
