package com.africinvest.migration.partitions.bloc102;

import com.africinvest.erp.domain.positionFieldsConfig.CashflowPositionFieldsLink;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFormulaEnum;
import com.africinvest.erp.domain.positionFieldsConfig.PositionLinkTypeEnum;
import com.africinvest.erp.repository.parameter.CashflowParametersConfigurationRepository;
import com.africinvest.erp.repository.positionFieldsConfig.CashflowPositionFieldsLinkRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

public class V1_468_0__removeCashflowPositionFieldsLinkofTypeFormula extends BaseJavaMigration {

    private final CashflowPositionFieldsLinkRepository cashflowPositionFieldsLinkRepository = SpringUtility.getBean(
            CashflowPositionFieldsLinkRepository.class);

    List<PositionFormulaEnum> PositionFormulaToKeep=List.of(PositionFormulaEnum.AMOUNT_DISBURSED_DIVIDED_BY_QUANTITY_DISBURSED);

    @Override
    @Transactional
    public void migrate(Context context) throws Exception {

        List<CashflowPositionFieldsLink> cashflowPositionFieldsLinks =
                cashflowPositionFieldsLinkRepository.findAll();
        List<CashflowPositionFieldsLink> cashflowPositionFieldsLinksToRemove = new ArrayList<>();
        cashflowPositionFieldsLinks.forEach(cashflowPositionFieldsLink -> {
            if(PositionLinkTypeEnum.FORMULA.equals(cashflowPositionFieldsLink.getPositionLinkTypeEnum()) &&
                    !PositionFormulaToKeep.contains(cashflowPositionFieldsLink.getPositionFormulaEnum()))
            {
                cashflowPositionFieldsLinksToRemove.add(cashflowPositionFieldsLink);
            }
        });
        cashflowPositionFieldsLinkRepository.deleteAll(cashflowPositionFieldsLinksToRemove);
    }
}
