package com.africinvest.migration.partitions.bloc51;

import com.africinvest.erp.enumerations.FundShareholdingTypeEnum;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;

public class V1_278_0__fundShareholdingInvestorTypesInitialization extends BaseJavaMigration {

    private final FundShareholdingRepository fundShareholdingRepository = SpringUtility.getBean(
            FundShareholdingRepository.class);

    @Override
    @Transactional
    public void migrate(Context context) throws Exception {
        fundShareholdingRepository.updateShareholdingInvestorsType(FundShareholdingTypeEnum.EQUITY);
    }
}
