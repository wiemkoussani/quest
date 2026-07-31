package com.africinvest.migration.partitions.bloc122;

import com.africinvest.erp.converters.mappers.InvestementCashflowTypeMapper;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.CashflowListFieldConfiguration;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.dto.cashflow.CashflowConfigurationDto;
import com.africinvest.erp.enumerations.AutoDerivationMode;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.CashflowSelectionCriteria;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.service.Parameter.ICashFlowParameterService;
import com.africinvest.migration.SpringUtility;
import jakarta.transaction.Transactional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.*;
import java.util.stream.Collectors;

public class V1_548_0__addcashflowSelectionCriteriaToCashflowFields extends BaseJavaMigration {


  private final CashflowFieldsRepository cashflowFieldsRepository= SpringUtility.getBean( CashflowFieldsRepository.class);
  private final ICashFlowParameterService cashFlowParameterService = SpringUtility.getBean(ICashFlowParameterService.class);
  private final InvestementCashflowTypeMapper investementCashflowTypeMapper = SpringUtility.getBean(InvestementCashflowTypeMapper.class);



  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    List<CashflowFields> cashflowFieldsList = cashflowFieldsRepository.findAll();
    List<CashflowFields> cashflowFieldsToBeSaved=new ArrayList<>();
    cashflowFieldsList.forEach(cashflowFields -> {

      if(cashflowFields.isAutoDerived()  &&
              AutoDerivationMode.LAST_TRANSACTION_NATURE.equals(cashflowFields.getAutoDerivationMode()) &&
              cashflowFields.getCashflowSelectionCriteria()==null
      )
      {
        cashflowFields.setCashflowSelectionCriteria(CashflowSelectionCriteria.LAST_TRANSACTION_NATURE_CASHFLOW);
        cashflowFieldsToBeSaved.add(cashflowFields);
      }

    });


    cashflowFieldsRepository.saveAll(cashflowFieldsToBeSaved);


  }

}
