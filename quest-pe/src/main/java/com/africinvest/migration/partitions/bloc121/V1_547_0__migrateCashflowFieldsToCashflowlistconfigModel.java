package com.africinvest.migration.partitions.bloc121;

import com.africinvest.erp.converters.mappers.InvestementCashflowTypeMapper;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.CashflowListFieldConfiguration;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.dto.cashflow.CashflowConfigurationDto;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.service.Parameter.ICashFlowParameterService;
import com.africinvest.migration.SpringUtility;
import jakarta.transaction.Transactional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.*;
import java.util.stream.Collectors;

public class V1_547_0__migrateCashflowFieldsToCashflowlistconfigModel extends BaseJavaMigration {


  private final CashflowFieldsRepository cashflowFieldsRepository= SpringUtility.getBean( CashflowFieldsRepository.class);
  private final ICashFlowParameterService cashFlowParameterService = SpringUtility.getBean(ICashFlowParameterService.class);
  private final InvestementCashflowTypeMapper investementCashflowTypeMapper = SpringUtility.getBean(InvestementCashflowTypeMapper.class);



  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    Map<String, List<InvestementCashflowType>> cashflowFieldTransactionsMap = new LinkedHashMap<>();
    CashflowConfigurationDto cashFlowParametersConfigurations= cashFlowParameterService.getCashflowParametersConfigurationByInstrumentType(
            null, "ALL");
    getCashflowFieldTransactionsFromCashFlowParametersConfiguration(cashflowFieldTransactionsMap, cashFlowParametersConfigurations);

    List<CashflowFields> cashflowFieldsList = cashflowFieldsRepository.findAll();
    List<CashflowFields> cashflowFieldsToBeSaved=new ArrayList<>();
    cashflowFieldsList.forEach(cashflowFields -> {

      if(CashflowFieldTypeEnum.CASHFLOW_LIST.equals(cashflowFields.getFieldType()))
      {
        if(cashflowFields.getTransactionTypeFilter()!=null && cashflowFields.getDisplayLabel()!=null
        && !cashflowFields.getDisplayLabel().isEmpty())
        {
          List<InvestementCashflowType> displayedTransactionNatures=cashflowFieldTransactionsMap.get(cashflowFields.getLabelKey());
          List<InvestementCashflowType> alreadyExistsTransactionNatures=getAlreadyExistsTransactionNatures(cashflowFields);
          Set<String> existingCodes = alreadyExistsTransactionNatures.stream()
                  .map(InvestementCashflowType::getCode)
                  .collect(Collectors.toSet());

          displayedTransactionNatures= displayedTransactionNatures.stream()
                  .filter(tr -> !existingCodes.contains(tr.getCode())).toList();
          if(!displayedTransactionNatures.isEmpty())
          {
            CashflowListFieldConfiguration config =new CashflowListFieldConfiguration();
            config.setCurrentTransactionTypeList(displayedTransactionNatures);
            config.setTransactionTypeFilter(cashflowFields.getTransactionTypeFilter());
            config.setDisplayLabel(cashflowFields.getDisplayLabel());
            cashflowFields.getCashflowListFieldConfigurations().add(config);
            cashflowFieldsToBeSaved.add(cashflowFields);
          }

        }

      }
      cashflowFieldsRepository.saveAll(cashflowFieldsToBeSaved);
    });





  }
  private List<InvestementCashflowType> getAlreadyExistsTransactionNatures(CashflowFields cashflowFields)
  {
    List<InvestementCashflowType> alreadyExistsTransactionNatures=new ArrayList<>();
    if( cashflowFields.getCashflowListFieldConfigurations()!=null)
    {
      cashflowFields.getCashflowListFieldConfigurations().forEach(config ->
      {
        alreadyExistsTransactionNatures.addAll(config.getCurrentTransactionTypeList());
      });

    }
    return alreadyExistsTransactionNatures;
  }

  private void getCashflowFieldTransactionsFromCashFlowParametersConfiguration(Map<String, List<InvestementCashflowType>> cashflowFieldTransactionsMap,
      CashflowConfigurationDto cashFlowParametersConfigurations) {


    cashFlowParametersConfigurations.getCashflowFieldsConfiguration().forEach(cashflowFields -> {
      cashflowFieldTransactionsMap.put(cashflowFields.getLabelKey(),new ArrayList<>());

      cashflowFields.getTransactionNatureParameters().forEach(transactionNatureParameters -> {

        boolean displayed = transactionNatureParameters.isDisplayed();

        if (displayed ) {
          cashflowFieldTransactionsMap.get(cashflowFields.getLabelKey())
                  .add(investementCashflowTypeMapper.investementCashflowTypeDtoToInvestementCashflowType(
                          transactionNatureParameters.getTransactionNature()));
        }
      });
    });
  }
}
