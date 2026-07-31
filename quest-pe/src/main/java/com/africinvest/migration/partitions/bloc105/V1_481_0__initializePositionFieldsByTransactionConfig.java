package com.africinvest.migration.partitions.bloc105;

import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.domain.position.PositionFields;
import com.africinvest.erp.domain.positionFieldsConfig.CashflowPositionFieldsLink;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFieldsTransactionConfig;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFormulaEnum;
import com.africinvest.erp.domain.positionFieldsConfig.PositionLinkTypeEnum;
import com.africinvest.erp.enumerations.CashflowInstrumentEnum;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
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

public class V1_481_0__initializePositionFieldsByTransactionConfig extends BaseJavaMigration {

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
                        List.of("Exit of Shares Perceived - ACTIONS"))
                .stream().collect(Collectors.toMap(InvestementCashflowType::getCode, Function.identity()));
        InvestementCashflowType exitOfSharesPerceivedTransaction = typesByCode.get("Exit of Shares Perceived - ACTIONS");
        if(exitOfSharesPerceivedTransaction == null) {
            exitOfSharesPerceivedTransaction=new InvestementCashflowType();
            exitOfSharesPerceivedTransaction.setCode("Exit of Shares Perceived - ACTIONS");
            exitOfSharesPerceivedTransaction.setDescription("Exit of Shares Perceived");
            exitOfSharesPerceivedTransaction.setInstrumentType(InstrumentTypeEnum.ACTION);
            exitOfSharesPerceivedTransaction.setActive(true);
            exitOfSharesPerceivedTransaction.setSign(0L);
            exitOfSharesPerceivedTransaction.setType(CashflowTypeEnum.OTHER);
            exitOfSharesPerceivedTransaction.setInstrument(CashflowInstrumentEnum.EQUITY);

            investementCashflowTypeRepository.save(exitOfSharesPerceivedTransaction);
        }


        //Position Fields Transaction Config
        PositionFieldsTransactionConfig positionFieldsTransactionConfig =
                getPositionFieldsTransactionConfigByTranscationNature(exitOfSharesPerceivedTransaction);

        //Cashflow Fields
        CashflowFields quantityOfSharesExitedPerceivedCashflowField = cashflowFieldsRepository.findByLabelAndLabelKey(
                "Quantity of Shares Exited Perceived",
                "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_PERCEIVED");



        //Position Fields
        PositionFields outstandingTotalValueOfSharesHeldAtCostPositionField = positionFieldsRepository.findByLabelAndLabelKey(
                "Outstanding Total Value Of Shares Held At Cost",
                "POSITION.FIELDS.OUTSTANDING_TOTAL_VALUE_OF_SHARES_HELD_AT_COST");

        PositionFields outstandingTotalValueOfSharesSubscribedPositionField = positionFieldsRepository.findByLabelAndLabelKey(
                "Outstanding Total Value Of Shares Subscribed",
                "POSITION.FIELDS.OUTSTANDING_TOTAL_VALUE_OF_SHARES_SUBSCRIBED");


        List<CashflowPositionFieldsLink> links = new ArrayList<>();
        CashflowPositionFieldsLink link1 = new CashflowPositionFieldsLink();
        CashflowPositionFieldsLink link2 = new CashflowPositionFieldsLink();



        //Exit of Shares Perceived Links

        link1 = new CashflowPositionFieldsLink(quantityOfSharesExitedPerceivedCashflowField, outstandingTotalValueOfSharesHeldAtCostPositionField, PositionLinkTypeEnum.FORMULA,
                PositionFormulaEnum.OUTSTANDING_TOTAL_VALUE_OF_SHARES_HELD_AT_COST_MINUS_QUANTITY_OF_SHARES_EXITED_PERCEIVED_MULTIPLIED_BY_TOTAL_VALUE_PER_SHARE);
        link2 = new CashflowPositionFieldsLink(quantityOfSharesExitedPerceivedCashflowField, outstandingTotalValueOfSharesSubscribedPositionField, PositionLinkTypeEnum.FORMULA,
                PositionFormulaEnum.OUTSTANDING_TOTAL_VALUE_OF_SHARES_SUBSCRIBED_MINUS_QUANTITY_OF_SHARES_EXITED_PERCEIVED_MULTIPLIED_BY_TOTAL_VALUE_PER_SHARE);

        links = List.of(link1,link2);

        List<CashflowPositionFieldsLink> existingLinks = positionFieldsTransactionConfig.getCashflowPositionFieldsLinks();

        List<CashflowPositionFieldsLink> filteredLinks = links.stream()
                .filter(link -> !existingLinks.contains(link))
                .collect(Collectors.toList());

        existingLinks.addAll(filteredLinks);

        positionFieldsTransactionConfigRepository.save(positionFieldsTransactionConfig);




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
