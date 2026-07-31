package com.africinvest.migration.partitions.bloc108;

import com.africinvest.erp.domain.parameter.CashflowFieldOption;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.dto.cashflow.CashflowFieldOptionDto;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.List;

public class V1_495_0__addTypeAndSortRankAndDisabledToCashflowFields extends BaseJavaMigration {

    private final CashflowFieldsRepository  cashflowFieldsRepository= SpringUtility.getBean( CashflowFieldsRepository.class);

    List<String> dateCashflowFieldKeys = List.of(
            "CASHFLOW.CASHFLOW_DIALOG.DUE_DATE_CAPITAL_CALL",
            "CASHFLOW.CASHFLOW_DIALOG.DUE_DATE",
            "CASHFLOW.CASHFLOW_DIALOG.VALUATION_DATE",
            "CASHFLOW.CASHFLOW_DIALOG.DATE_OF_DISBURSEMENT",
            "CASHFLOW.CASHFLOW_DIALOG.INVOICE_DATE",
            "CASHFLOW.CASHFLOW_DIALOG.NET_INTERESTS_PAYMENT_DATE",
            "CASHFLOW.CASHFLOW_DIALOG.TRANSACTION_FEES_PAYMENT_DATE",
            "CASHFLOW.CASHFLOW_DIALOG.FIXED_INTERESTS_PAYMENT_DATE",
            "CASHFLOW.CASHFLOW_DIALOG.VARIABLE_INTERESTS_PAYMENT_DATE",
            "CASHFLOW.CASHFLOW_DIALOG.LATE_INTERESTS_PAYMENT_DATE",
            "CASHFLOW.CASHFLOW_DIALOG.DATE",
            "CASHFLOW.CASHFLOW_DIALOG.WITHHOLDING_TAX_TO_DEDUCT_PAYMENT_DATE",
            "CASHFLOW.CASHFLOW_DIALOG.PRINCIPAL_PAYMENT_DATE"
    );
    List<String> disabledCashflowFieldKeys=List.of( "CASHFLOW.EXCHANGE_RATE",
            "CASHFLOW.CASHFLOW_DIALOG.AVERAGE_ACQUISITION_VALUE_PER_SHARE_PAID");

    List<String> fileCashflowFieldKeys=List.of(
            "CASHFLOW.CASHFLOW_DIALOG.WORKINGS");

    List<String> multiCurrencyCashflowFieldKeys=List.of(
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_OF_SHARES_EXITED_PERCEIVED",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_NOMINAL_VALUE_OF_SHARES_EXITED_PERCEIVED",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_PREMIUM_VALUE_OF_SHARES_EXITED_PERCEIVED",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_CAPITAL_GAIN_OR_LOSS_BASED_ON_TRANSACTION_BASED_METHOD",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_CAPITAL_GAIN_OR_LOSS_BASED_ON_WEIGHTED_AVERAGE_COST_METHOD",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_OF_SHARES_EXITED_COMMITED",
            "CASHFLOW.CASHFLOW_DIALOG.AMOUNT_CALLED",
            "CASHFLOW.CASHFLOW_DIALOG.HARD_AMOUNT_COMMITTED",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_OF_SHARES",
            "CASHFLOW.CASHFLOW_DIALOG.AMOUNT_DISBURSED",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_NOMINAL_ACQUIRED",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_ACQUISITION_FEES",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_DUE",
            "CASHFLOW.CASHFLOW_DIALOG.TRANSACTION_FEE_DUE",
            "CASHFLOW.CASHFLOW_DIALOG.DIVIDENDS_DUE",
            "CASHFLOW.CASHFLOW_DIALOG.BOARD_ALLOWANCE_FEE_DUE",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_RECEIVED",
            "CASHFLOW.CASHFLOW_DIALOG.TRANSACTION_FEE_PERCEIVED",
            "CASHFLOW.CASHFLOW_DIALOG.DIVIDENDS_PERCEIVED",
            "CASHFLOW.CASHFLOW_DIALOG.BOARD_ALLOWANCE_FEE_PERCEIVED",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_COMMITTED_BASED_ON_THE_TRANSACTION_BASED_METHOD",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_CAPITAL_GAIN_OR_LOSS_ON_SHARES_EXITED_COMMITTED_BASED_ON_THE_WEIGHTED_AVERAGE_COST_METHOD",
            "CASHFLOW.CASHFLOW_DIALOG.VALUATION",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_AMOUNT_SOLD",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_TRANSFER_COSTS",
            "CASHFLOW.CASHFLOW_DIALOG.PRINCIPAL_INVOICED",
            "CASHFLOW.CASHFLOW_DIALOG.PRINCIPAL_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.NET_INTERESTS_INVOICED",
            "CASHFLOW.CASHFLOW_DIALOG.NET_INTERESTS_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.TRANSACTION_FEES_INVOICED",
            "CASHFLOW.CASHFLOW_DIALOG.TRANSACTION_FEES_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.FIXED_INTERESTS_INVOICED",
            "CASHFLOW.CASHFLOW_DIALOG.FIXED_INTERESTS_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.VARIABLE_INTERESTS_INVOICED",
            "CASHFLOW.CASHFLOW_DIALOG.VARIABLE_INTERESTS_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.LATE_INTERESTS_INVOICED",
            "CASHFLOW.CASHFLOW_DIALOG.LATE_INTERESTS_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.WITHHOLDING_TAX_TO_DEDUCT_INVOICED",
            "CASHFLOW.CASHFLOW_DIALOG.WITHHOLDING_TAX_TO_DEDUCT_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.SOFT_AMOUNT_COMMITTED"
    );
    List<String> NumberCashflowFieldKeys = List.of(
            "CASHFLOW.AMOUNT_IN_FCY",
            "CASHFLOW.CASHFLOW_DIALOG.AMOUNT_IN_LCY",
            "CASHFLOW.AMOUNT_IN_LCY",
            "CASHFLOW.EXCHANGE_RATE",
            "CASHFLOW.CASHFLOW_DIALOG.AMOUNT_INVESTED_BY_SPV",
            "CASHFLOW.REALIZED",
            "CASHFLOW.NUMBER_SHARES",
            "CASHFLOW.PRICE_PER_SHARE",
            "CASHFLOW.NOMINAL_VALUE_IN_LCY",
            "CASHFLOW.AVG_COST_PER_SHARE",
            "CASHFLOW.CASHFLOW_DIALOG.BALANCE_LOAN",
            "CASHFLOW.CASHFLOW_DIALOG.NUMBER_OF_CB",
            "CASHFLOW.CASHFLOW_DIALOG.PRICE_PER_CB",
            "CASHFLOW.SHARE_PREMUIM",
            "CASHFLOW.CASHFLOW_DIALOG.DISBURSED_QUANTITY",
            "CASHFLOW.CASHFLOW_DIALOG.UNIT_PRICE",
            "CASHFLOW.CASHFLOW_DIALOG.ACQUIRED_QUANTITY",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE",
            "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_COMMITTED",
            "CASHFLOW.CASHFLOW_DIALOG.QUANTITY_OF_SHARES_EXITED_PERCEIVED",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE_EXITED",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_VALUE_PER_SHARE_EXIT_COMMITTED",
            "CASHFLOW.CASHFLOW_DIALOG.AVERAGE_ACQUISITION_VALUE_PER_SHARE_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.ISSUANCE_PREMIUM_PER_SHARE",
            "CASHFLOW.PRE_MONEY_EVALUATION",
            "CASHFLOW.POST_MONEY_EVALUATION",
            "CASHFLOW.EBITDA_MULTIPLE",
            "CASHFLOW.SALES",
            "CASHFLOW.PRICE_TO_BOOK",
            "CASHFLOW.CASHFLOW_DIALOG.TOTAL_QUANTITY_SOLD",
            "CASHFLOW.CASHFLOW_DIALOG.UNIT_PRICE_OF_SALE",
            "CASHFLOW.CASHFLOW_DIALOG.UNIT_TRANSFER_COSTS",
            "CASHFLOW.CASHFLOW_DIALOG.INVOICE_NUMBER",
            "CASHFLOW.YEAR_OF_REFERENCE",
            " CASHFLOW.CASHFLOW_DIALOG.PER"
    );
    List<String> radioCashflowFieldKeys=List.of(
            "CASHFLOW.CASHFLOW_DIALOG.ARE_NET_INTERESTS_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.ARE_TRANSACTION_FEES_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.ARE_FIXED_INTERESTS_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.ARE_VARIABLE_INTERESTS_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.ARE_LATE_INTERESTS_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.ARE_WITHHOLDING_TAX_TO_DEDUCT_PAID",
            "CASHFLOW.CASHFLOW_DIALOG.IS_PRINCIPAL_PAID"
    );

    List<String> searchCashflowFieldKeys = List.of(
            "CASHFLOW.OPTIONS",
            "CASHFLOW.CASHFLOW_DIALOG.CURRENCY_CASHFLOW",
            "CASHFLOW.CASHFLOW_DIALOG.VALUATION_METHOD",
            "CASHFLOW.EXIT_TYPE",
            "CASHFLOW.STAGE",
            "CASHFLOW.CASHFLOW_DIALOG.CALCULATION_METHOD"
    );
    List<String> textCashflowFieldKeys = List.of(
            "CASHFLOW.CASHFLOW_DIALOG.CAPITAL_CALL_NUMBER",
            "CASHFLOW.CASHFLOW_DIALOG.SHARE_NUMBER"
    );


    @Transactional
    @Override
    public void migrate(Context context) throws Exception {

        List<CashflowFields> cashflowFieldsList = cashflowFieldsRepository.findAll();
        cashflowFieldsList.forEach(cashflowField -> {
            if(cashflowField.getLabelKey()==null){
                if("PER".equals(cashflowField.getLabel()))
                {
                    cashflowField.setLabelKey("CASHFLOW.CASHFLOW_DIALOG.PER");
                }
                if("Valuation Method".equals(cashflowField.getLabel()))
                {
                    cashflowField.setLabelKey("CASHFLOW.CASHFLOW_DIALOG.VALUATION_METHOD");
                }
                if("Stage".equals(cashflowField.getLabel()))
                {
                    cashflowField.setLabelKey("CASHFLOW.STAGE");
                }

            }

            if(cashflowField.getLabelKey()!=null && multiCurrencyCashflowFieldKeys.contains(cashflowField.getLabelKey()))
            {
                cashflowField.setFieldType(CashflowFieldTypeEnum.MULTICURRENCY);
            }
            else  if(cashflowField.getLabelKey()!=null && NumberCashflowFieldKeys.contains(cashflowField.getLabelKey()))
            {
                cashflowField.setFieldType(CashflowFieldTypeEnum.NUMBER);
            }
            else  if(cashflowField.getLabelKey()!=null && dateCashflowFieldKeys.contains(cashflowField.getLabelKey()))
            {
                cashflowField.setFieldType(CashflowFieldTypeEnum.DATE);
            }
            else  if(cashflowField.getLabelKey()!=null && fileCashflowFieldKeys.contains(cashflowField.getLabelKey()))
            {
                cashflowField.setFieldType(CashflowFieldTypeEnum.FILE);
            }
            else  if(cashflowField.getLabelKey()!=null && radioCashflowFieldKeys.contains(cashflowField.getLabelKey()))
            {
                cashflowField.setFieldType(CashflowFieldTypeEnum.RADIO);
                cashflowField.getOptions().clear();
                CashflowFieldOption yesOption = new CashflowFieldOption();
                yesOption.setOptionName("yes");
                yesOption.setFrenchOptionName("oui");
                yesOption.setOptionOrder(0);

                CashflowFieldOption noOption = new CashflowFieldOption();
                noOption.setOptionName("no");
                noOption.setFrenchOptionName("non");
                noOption.setOptionOrder(1) ;

                cashflowField.getOptions().add(yesOption);
                cashflowField.getOptions().add(noOption);
            }
            else  if(cashflowField.getLabelKey()!=null && searchCashflowFieldKeys.contains(cashflowField.getLabelKey()))
            {
                cashflowField.setFieldType(CashflowFieldTypeEnum.SEARCH);
            }
            else  if(cashflowField.getLabelKey()!=null && textCashflowFieldKeys.contains(cashflowField.getLabelKey()))
            {
                cashflowField.setFieldType(CashflowFieldTypeEnum.TEXT);
            }

            if(cashflowField.getLabelKey()!=null && disabledCashflowFieldKeys.contains(cashflowField.getLabelKey()))
            {
                cashflowField.setDisabled(true);
            }

        });
        cashflowFieldsRepository.saveAll(cashflowFieldsList);

    }


}
