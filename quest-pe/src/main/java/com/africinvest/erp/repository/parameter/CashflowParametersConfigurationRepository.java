package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.CashflowParametersConfiguration;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CashflowParametersConfigurationRepository
    extends CrudRepository<CashflowParametersConfiguration, Long>,
    RevisionRepository<CashflowParametersConfiguration, Long, Integer> {

  List<CashflowParametersConfiguration> findAll();

  List<CashflowParametersConfiguration> findByTransactionNature(
      InvestementCashflowType transactionType);

  List<CashflowParametersConfiguration> findByTransactionNature_CodeAndMandatoryIsTrue(
      String transactionNatureCode);

  List<CashflowParametersConfiguration> findByTransactionNature_CodeAndDisplayedIsTrue(
      String transactionNatureCode);

  void deleteByAssociatedField(CashflowFields cashflowField);

  /**
   * Find all cashflow field configurations for a given transaction nature.
   */
  List<CashflowParametersConfiguration> findByTransactionNature_Id(Long transactionNatureId);


}
