package com.africinvest.migration.partitions.bloc103;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.domain.position.PositionFields;
import com.africinvest.erp.domain.positionFieldsConfig.CashflowPositionFieldsLink;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFieldsTransactionConfig;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFormulaEnum;
import com.africinvest.erp.domain.positionFieldsConfig.PositionLinkTypeEnum;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.erp.repository.position.PositionFieldsRepository;
import com.africinvest.erp.repository.positionFieldsConfig.CashflowPositionFieldsLinkRepository;
import com.africinvest.erp.repository.positionFieldsConfig.PositionFieldsTransactionConfigRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class V1_474_0__initializePositionFieldsByTransactionConfig extends BaseJavaMigration {

    private final InvestementCashflowTypeRepository investementCashflowTypeRepository = SpringUtility.getBean(
            InvestementCashflowTypeRepository.class);
    private final CashflowFieldsRepository cashflowFieldsRepository = SpringUtility.getBean(
            CashflowFieldsRepository.class);
    private final PositionFieldsRepository positionFieldsRepository = SpringUtility.getBean(
            PositionFieldsRepository.class);
    private final CashflowPositionFieldsLinkRepository cashflowPositionFieldsLinkRepository = SpringUtility.getBean(
            CashflowPositionFieldsLinkRepository.class);
    private final PositionFieldsTransactionConfigRepository positionFieldsTransactionConfigRepository = SpringUtility.getBean(
            PositionFieldsTransactionConfigRepository.class);

    @Override
    @Transactional
    public void migrate(Context context) throws Exception {

        //Transaction Natures
        Map<String, InvestementCashflowType> typesByCode = investementCashflowTypeRepository
                .findByCodes(
                        List.of("PAYMENT - EQUITY"))
                .stream().collect(Collectors.toMap(InvestementCashflowType::getCode, Function.identity()));
        InvestementCashflowType paymentEquityTransaction = typesByCode.get("PAYMENT - EQUITY");



        //Cashflow Fields
        CashflowFields disbursedQuantityCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey("Disbursed Quantity",
                "CASHFLOW.CASHFLOW_DIALOG.DISBURSED_QUANTITY");



        //Position Fields
        PositionFields averageAcquisitionValuePerSharePaidPositionField = positionFieldsRepository.findByLabelAndLabelKey("Average Acquisition Value Per Share Paid",
                "POSITION.FIELDS.AVERAGE_ACQUISITION_VALUE_PER_SHARE_PAID");


        List<CashflowPositionFieldsLink> links = new ArrayList<>();
        CashflowPositionFieldsLink link1 = new CashflowPositionFieldsLink();



        //payment Equity Links

        link1 = new CashflowPositionFieldsLink(disbursedQuantityCashflowField, averageAcquisitionValuePerSharePaidPositionField, PositionLinkTypeEnum.FORMULA,
                PositionFormulaEnum.AMOUNT_DISBURSED_DIVIDED_BY_QUANTITY_DISBURSED);

        links = cashflowPositionFieldsLinkRepository.saveAll(List.of(link1));
        positionFieldsTransactionConfigRepository.save(new PositionFieldsTransactionConfig(paymentEquityTransaction, links));




    }


}
