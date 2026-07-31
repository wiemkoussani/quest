package com.africinvest.migration.partitions.bloc83;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Map;

public class V1_396_0__updateCashflowFieldsLabels extends BaseJavaMigration {

  private final CashflowFieldsRepository cashflowFieldsRepository = SpringUtility.getBean(CashflowFieldsRepository.class);

  Map<String, String> labels = Map.of(
      "Amount Called IC", "Amount Called",
      "Total Nominal Acquired Ic", "Total Nominal Acquired",
      "Total Acquisition Fees Ic", "Total Acquisition Fees",
      "Amount Disbursed Ic", "Amount Disbursed",
      "Valuation Ic", "Valuation",
      "Total Amount Sold Ic", "Total Amount Sold",
      "Total Transfer Costs Ic", "Total Transfer Costs"
  );

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<CashflowFields> cashflowFields = cashflowFieldsRepository.findByLabelIsIn(labels.keySet());
    cashflowFields.forEach(cashflowField -> cashflowField.setLabel(labels.get(cashflowField.getLabel())));
  }

}
