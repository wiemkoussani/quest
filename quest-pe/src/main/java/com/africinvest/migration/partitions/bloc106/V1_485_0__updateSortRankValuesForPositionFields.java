package com.africinvest.migration.partitions.bloc106;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.domain.position.PositionFields;
import com.africinvest.erp.domain.positionFieldsConfig.CashflowPositionFieldsLink;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFieldsTransactionConfig;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFormulaEnum;
import com.africinvest.erp.domain.positionFieldsConfig.PositionLinkTypeEnum;
import com.africinvest.erp.enumerations.Cashflow.PositionTypeEnum;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class V1_485_0__updateSortRankValuesForPositionFields extends BaseJavaMigration {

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

        Map<String, Integer> sortRankMap = new LinkedHashMap<>();

        List<String> orderedPositionFieldsLabelsOfTypeAmount = List.of(
                "Soft Amount Committed",
                "Hard Amount Committed",
                "Amount Called",
                "Soft Committed Uncalled",
                "Hard Committed Uncalled",
                "Total Amount Paid",
                "Amount Disbursed",
                "Total Nominal Value of Shares Paid",
                "Total Premium Value of Shares Paid",
                "Total Value Of Shares Subscribed Vs Total Value Of Shares Paid",
                "Amount Called Not Disbursed",
                "Hard Committed Not Disbursed",
                "Total Value Of Shares Exited Committed",
                "Total capital gain or loss on shares exited committed transaction method",
                "Total capital gain or loss on shares exited committed weighted cost method",
                "Total Value Of Shares Exited Perceived",
                "Total Nominal Value Of Shares Exited Perceived",
                "Total Premium Value Of Shares Exited Perceived",
                "Total Capital Gain or Loss Based on the Transaction Based Method",
                "Total Capital Gain or Loss Based on the Weighted Average Cost Method",
                "Outstanding Total Value Of Shares Held At Cost",
                "Outstanding Total Value Of Shares Subscribed",
                "Average Acquisition Value Per Share Paid",
                "Total Capital Gain or Loss on Shares Exited Due",
                "Transaction Fee Due Proceeds",
                "Dividends Due Proceeds",
                "Board Allowance Fee Due",
                "Total Revenues Due",
                "Total Capital Gain or Loss on Shares Exited Received",
                "Transaction Fee Perceived",
                "Dividends Perceived",
                "Board Allowance Fee Perceived",
                "Total Revenues Perceived",
                "Total Capital Gain or Loss on Shares Exited Due Vs Total Capital Gain or Loss on Shares Exited Received",
                "Transaction Fee Due Vs Transaction Fee Perceived",
                "Dividends Due Vs Dividends Perceived",
                "Board Allowance Fee Due Vs Board Allowance Fee Perceived",
                "Total Revenues Due Vs Total Revenues Perceived"

       );
        List<String> orderedPositionFieldsLabelsOfTypeQuantity = List.of(
                "Total Acquired Quantity",
                "Quantity Disbursed",
                "Quantity Of Shares Subscribed Vs Quantity Of Shares Paid",
                "Quantity Of Shares Exited Committed",
                "Quantity Of Shares Exited Perceived",
                "Quantity Of Shares Exited Committed Vs Quantity Of Shares Exited Perceived",
                "Outstanding Quantity Of Shares Held",
                "Outstanding Quantity Of Shares Subscribed"
                );

        int c=0;
        for (int i=0; i < orderedPositionFieldsLabelsOfTypeAmount.size(); i++) {
            sortRankMap.put(orderedPositionFieldsLabelsOfTypeAmount.get(i), c);
            c++;

        }
        for (int i=0; i < orderedPositionFieldsLabelsOfTypeQuantity.size(); i++) {
            sortRankMap.put(orderedPositionFieldsLabelsOfTypeQuantity.get(i), c);
            c++;
        }


        List<PositionFields> positionFields= positionFieldsRepository.findAll();
        positionFields.forEach(p->{
            if(sortRankMap.containsKey(p.getLabel()))
            {
                p.setSortRank(sortRankMap.get(p.getLabel()));
            }
            if(orderedPositionFieldsLabelsOfTypeAmount.contains(p.getLabel()))
            {
                p.setPositionType(PositionTypeEnum.AMOUNT);
            }
            else
            {
                p.setPositionType(PositionTypeEnum.QUANTITY);
            }

        });
        positionFieldsRepository.saveAll(positionFields);

    }
}
