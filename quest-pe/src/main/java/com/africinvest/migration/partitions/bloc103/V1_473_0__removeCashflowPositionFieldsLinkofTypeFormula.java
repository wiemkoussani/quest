package com.africinvest.migration.partitions.bloc103;

import com.africinvest.erp.domain.positionFieldsConfig.CashflowPositionFieldsLink;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFormulaEnum;
import com.africinvest.erp.domain.positionFieldsConfig.PositionLinkTypeEnum;
import com.africinvest.erp.repository.positionFieldsConfig.CashflowPositionFieldsLinkRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

public class V1_473_0__removeCashflowPositionFieldsLinkofTypeFormula extends BaseJavaMigration {

    private final CashflowPositionFieldsLinkRepository cashflowPositionFieldsLinkRepository = SpringUtility.getBean(
            CashflowPositionFieldsLinkRepository.class);

    List<PositionFormulaEnum> PositionFormulaToKeep=List.of();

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
