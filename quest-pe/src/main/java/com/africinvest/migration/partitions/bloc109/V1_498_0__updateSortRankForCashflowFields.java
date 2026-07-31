package com.africinvest.migration.partitions.bloc109;


import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class V1_498_0__updateSortRankForCashflowFields extends BaseJavaMigration {


    private final CashflowFieldsRepository cashflowFieldsRepository = SpringUtility.getBean(
            CashflowFieldsRepository.class);


    @Override
    @Transactional
    public void migrate(Context context) throws Exception {

        Map<String, Integer> sortRankMap = new LinkedHashMap<>();

        List<String> orderedCashflowFieldsLabels = List.of(
                "Soft Amount Committed",
                "Hard Amount Committed",
                "Capital call Number" ,
                "Amount Called",
                "Due date",
                "Acquired quantity",
                "Calculation method",
                "Unit Price",
                "Total Value per Share",
                "Total Value Of Shares",
                "Disbursed Quantity",
                "Share number",
                "Amount Disbursed",
                "Total Nominal Value of Shares Paid",
                "Total Premium Value of Shares Paid",
                "Quantity of Shares Exited Committed",
                "Total Value per Share Exit Committed",
                "Average Acquisition Value per Share Paid",
                "Total Value of Shares Exited Committed",
                "Total capital gain or loss on shares exited committed transaction method",
                "Total capital gain or loss on shares exited committed weighted cost method",
                "Quantity of Shares Exited Perceived",
                "Total Value per Share Exited",
                "Total Value of Shares Exited Perceived",
                "Total Nominal Value of Shares Exited Perceived",
                "Total Premium Value of Shares Exited Perceived",
                "Total Capital Gain or Loss Based on the Transaction Based Method",
                "Total Capital Gain or Loss Based on the Weighted Average Cost Method",
                "Total Capital Gain or Loss on Shares Exited Due",
                "Transaction Fee Due Proceeds",
                "Dividends Due Proceeds",
                "Board Allowance Fee Due",
                "Total Capital Gain or Loss on Shares Exited Received",
                "Transaction Fee Perceived",
                "Dividends Perceived",
                "Board Allowance Fee Perceived"

       );

        int c=0;
        for (int i=0; i < orderedCashflowFieldsLabels.size(); i++) {
            sortRankMap.put(orderedCashflowFieldsLabels.get(i), c);
            c++;

        }


        List<CashflowFields> cashflowFields= cashflowFieldsRepository.findAll();
        cashflowFields.forEach(field->{
            if(sortRankMap.containsKey(field.getLabel()))
            {
               field.setSortRank(sortRankMap.get(field.getLabel()));
            }


        });
        cashflowFieldsRepository.saveAll(cashflowFields);

    }
}
