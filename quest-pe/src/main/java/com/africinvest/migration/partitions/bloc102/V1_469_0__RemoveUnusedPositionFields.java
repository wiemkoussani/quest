package com.africinvest.migration.partitions.bloc102;

import com.africinvest.erp.domain.position.PositionFields;
import com.africinvest.erp.repository.position.PositionFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

public class V1_469_0__RemoveUnusedPositionFields extends BaseJavaMigration {

    private final PositionFieldsRepository positionFieldsRepository = SpringUtility.getBean(
            PositionFieldsRepository.class);

    List<String> usedPositionFieldsLabel = List.of(
            "Soft Amount Committed",
            "Hard Amount Committed",
            "Soft Committed Uncalled",
            "Hard Committed Uncalled",
            "Amount Disbursed",
            "Amount Called Not Disbursed",
            "Quantity Disbursed",
            "Hard Committed Not Disbursed",
            "Total Acquired Quantity",
            "Total Amount Paid",
            "Amount Called",
            "Total Nominal Value of Shares Paid",
            "Total Premium Value of Shares Paid",
            "Outstanding Total Value Of Shares Held At Cost",
            "Total Value Of Shares Subscribed Vs Total Value Of Shares Paid",
            "Average Acquisition Value Per Share Paid",
            "Quantity Of Shares Subscribed Vs Quantity Of Shares Paid",
            "Outstanding Quantity Of Shares Held",
            "Total Value Of Shares Exited Committed",
            "Total Value Of Shares Exited Perceived",
            "Total Nominal Value Of Shares Exited Perceived",
            "Total Premium Value Of Shares Exited Perceived",
            "Outstanding Total Value Of Shares Subscribed",
            "Outstanding Amount Called",
            "Quantity Of Shares Exited Committed",
            "Quantity Of Shares Exited Committed Vs Quantity Of Shares Exited Perceived",
            "Quantity Of Shares Exited Perceived",
            "Outstanding Quantity Of Shares Subscribed",
            "Total Capital Gain or Loss Based on the Transaction Based Method",
            "Total Capital Gain or Loss Based on the Weighted Average Cost Method"
    );
    @Override
    @Transactional
    public void migrate(Context context) throws Exception {
        List<PositionFields> allPostionFields =positionFieldsRepository.findAll();
        List<PositionFields> unusedPostionFields = new ArrayList<>();
        for (PositionFields postionField : allPostionFields) {
            if (!usedPositionFieldsLabel.contains(postionField.getLabel())) {
                unusedPostionFields.add(postionField);
            }
        }
        positionFieldsRepository.deleteAll(unusedPostionFields);


    }
}