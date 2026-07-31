package com.africinvest.migration.partitions.bloc120;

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

public class V1_541_0__addFormulaLinkToActionsIssuedFromConversionTransaction extends BaseJavaMigration {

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
                        List.of("Actions issues de la conversion - ACTIONS"))
                .stream().collect(Collectors.toMap(InvestementCashflowType::getCode, Function.identity()));
        InvestementCashflowType actionsissuedFromConversionTransaction = typesByCode.get("Actions issues de la conversion - ACTIONS");

        if(actionsissuedFromConversionTransaction != null) {


            //Position Fields Transaction Config
            PositionFieldsTransactionConfig positionFieldsTransactionConfig =
                    getPositionFieldsTransactionConfigByTranscationNature(actionsissuedFromConversionTransaction);

            //Cashflow Fields
            CashflowFields quantityOfSharesResultingFromConversionCashflowField = cashflowFieldsRepository.findByLabelKey(
                    "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_RESULTING_FROM_CONVERSION");


            //Position Fields
            PositionFields averageAcquisitionValuePerSharePaidPositionField = positionFieldsRepository.findByLabelAndLabelKey("Average Acquisition Value Per Share Paid",
                    "POSITION.FIELDS.AVERAGE_ACQUISITION_VALUE_PER_SHARE_PAID");


            List<CashflowPositionFieldsLink> links = new ArrayList<>();
            CashflowPositionFieldsLink link1 = new CashflowPositionFieldsLink();


            //payment Equity Links

            link1 = new CashflowPositionFieldsLink(quantityOfSharesResultingFromConversionCashflowField, averageAcquisitionValuePerSharePaidPositionField, PositionLinkTypeEnum.FORMULA,
                    PositionFormulaEnum.AMOUNT_DISBURSED_DIVIDED_BY_QUANTITY_DISBURSED);

            links = List.of(link1);

            List<CashflowPositionFieldsLink> existingLinks = positionFieldsTransactionConfig.getCashflowPositionFieldsLinks();

            List<CashflowPositionFieldsLink> filteredLinks = links.stream()
                    .filter(link -> !existingLinks.contains(link))
                    .collect(Collectors.toList());

            existingLinks.addAll(filteredLinks);

            positionFieldsTransactionConfigRepository.save(positionFieldsTransactionConfig);


        }

    }

    private PositionFieldsTransactionConfig getPositionFieldsTransactionConfigByTranscationNature  (InvestementCashflowType transactionNature) {
       List<PositionFieldsTransactionConfig>positionFieldsTransactionConfigList= positionFieldsTransactionConfigRepository.
               findByTransactionNatureCode(transactionNature.getCode());
        for (PositionFieldsTransactionConfig config : positionFieldsTransactionConfigList) {
            if (config.getCashflowPositionFieldsLinks() != null && !config.getCashflowPositionFieldsLinks().isEmpty()) {
                return config;
            }
        }

        return new PositionFieldsTransactionConfig(transactionNature,new ArrayList<>());
    }

}
