package com.africinvest.migration.partitions.bloc100;

import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.enumerations.CashflowInstrumentEnum;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class V1_458_0__AddNewCashflowTransactionNatures extends BaseJavaMigration {

    private final InvestementCashflowTypeRepository investementCashflowTypeRepository = SpringUtility.getBean(
            InvestementCashflowTypeRepository.class);

    @Override
    @Transactional
    public void migrate(Context context) throws Exception {

        InvestementCashflowType paymentEquity = new InvestementCashflowType(
                true,
                "PAYMENT - EQUITY",
                "Payment Equity",
                CashflowInstrumentEnum.EQUITY,
                InstrumentTypeEnum.ACTION,
                0L,
                false,
                CashflowTypeEnum.OTHER);

        InvestementCashflowType exitOfSharesPerceived = new InvestementCashflowType(
                true,
                "Exit of Shares Perceived",
                "Exit of Shares Perceived",
                CashflowInstrumentEnum.EQUITY,
                InstrumentTypeEnum.ACTION,
                0L,
                false,
                CashflowTypeEnum.OTHER);



        List<InvestementCashflowType> investmentCashflowTypes = new ArrayList<>(List.of(
                paymentEquity,
                exitOfSharesPerceived

        ));

        Set<String> existingCodes = StreamSupport.stream(investementCashflowTypeRepository.findAll().spliterator(), false)
                .map(InvestementCashflowType::getCode)
                .collect(Collectors.toSet());

        List<InvestementCashflowType> newCashflowTypes = investmentCashflowTypes.stream()
                .filter(type -> !existingCodes.contains(type.getCode()))
                .collect(Collectors.toList());

        if (!newCashflowTypes.isEmpty()) {
            investementCashflowTypeRepository.saveAll(newCashflowTypes);
        } else {
            System.out.println("No new investment cashflow types to add.");
        }

    }
}
