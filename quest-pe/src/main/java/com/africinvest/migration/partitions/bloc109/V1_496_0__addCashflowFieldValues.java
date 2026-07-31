package com.africinvest.migration.partitions.bloc109;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.CashflowFieldSingularValue;
import com.africinvest.erp.domain.fund.CashflowFieldValues;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.migration.SpringUtility;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.lang.reflect.Field;
import java.util.*;

public class V1_496_0__addCashflowFieldValues extends BaseJavaMigration {

    private final FundCashflowRepository cashflowRepository= SpringUtility.getBean(FundCashflowRepository.class);
    private  final CashflowFieldsRepository cashflowFieldsRepository= SpringUtility.getBean(CashflowFieldsRepository.class);
    private final DocumentMapper documentMapper = SpringUtility.getBean(DocumentMapper.class);
    Set<String> cashflowFieldsToIgnore = Set.of( "company",
            "creationDate",
            "cessionDate",
            "description",
            "date",
            "fund",
            "id",
            "transactionNature",
            "deal",
            "instrument",
            "enableAutoConversion",
            "documents",
            "loanPortion",
            "loan",
            "averageCostPricePerShare",
            "amountInLcy",
            "amountInvestedInSPV",
            "amountInFcy",
            "balanceLoan",
            "exchangeRate",
            "ebitdaMultiple",
            "exitType",
            "numberOfShares",
            "nominalValue",
            "numberOfCB",
            "pricePerShare",
            "pricePerCB",
            "preMoneyValuation",
            "postMoneyValuation",
            "partialExitCashflow",
            "per",
            "priceToBook",
            "partCedeeEquity",
            "partNonCedeeEquity",
            "partCedeeDebt",
            "partNonCedeeDebt",
            "stockAction",
            "unrealizadCashflow",
            "multipleSales",
            "realized",
            "valuationMethod",
            "currency",
            "yearOfReference",
            "cashflowStage",
            "sharePremium",
            "options",
            "calculationMethod",
            "cashflowFieldValues");


    @Transactional
    @Override
    public void migrate(Context context) throws Exception {

        HashMap<String,CashflowFields> cashflowFieldsMap=new HashMap<>();
        cashflowFieldsRepository.findByActiveTrueAndIsPrincipalFieldFalseOrderBySortRankAsc().forEach((cashflowFields) -> {
            cashflowFieldsMap.put(cashflowFields.getLabel(),cashflowFields);
        });
        List<FundCashflow> cashflowsList = cashflowRepository.findAll();
        cashflowsList.forEach(cashflow -> {
            List<CashflowFieldValues> cashflowFieldValues=cashflow.getCashflowFieldValues();
            Set<String> existingFieldLabels = new HashSet<>() ;
            for(CashflowFieldValues fieldValues : cashflowFieldValues){
                existingFieldLabels.add(fieldValues.getCashflowField().getLabel());
            }
            for (Field field : FundCashflow.class.getDeclaredFields()) {
                field.setAccessible(true);
                try {
                    String fieldName = field.getName();
                    if(!cashflowFieldsToIgnore.contains(fieldName)){
                        String cashflowFieldLabel= getLabelFromFieldName(fieldName);
                       CashflowFields  cashflowFields = cashflowFieldsMap.get(cashflowFieldLabel);
                        if(cashflowFields!=null) {
                            boolean valueAlreadyExists = existingFieldLabels.contains(cashflowFields.getLabel());

                            if(!valueAlreadyExists){
                                CashflowFieldValues fieldValues = new CashflowFieldValues();
                                fieldValues.setCashflowField(cashflowFields);
                                fieldValues.setValues(new ArrayList<>());
                                Object value = field.get(cashflow);
                                CashflowFieldSingularValue cashflowFieldSingularValue = new CashflowFieldSingularValue();
                                if(value instanceof MultiCurrencyAmount multiCurrencyAmount)
                                {
                                    cashflowFieldSingularValue.setAmountValue(multiCurrencyAmount);
                                }
                                else if( value instanceof Parameter parameter)
                                {
                                    cashflowFieldSingularValue.setValue(String.valueOf(parameter.getValue()) );
                                    cashflowFieldSingularValue.setFrenchValue(String.valueOf(parameter.getValue()));
                                }
                                else if( value instanceof com.africinvest.erp.domain.parameter.Currency currency)
                                {
                                    cashflowFieldSingularValue.setValue(String.valueOf(currency.getName()) );
                                    cashflowFieldSingularValue.setFrenchValue(String.valueOf(currency.getName()) );
                                }
                                else if (value instanceof List<?> list && list.stream().allMatch(Document.class::isInstance)) {
                                    List<Document> documents = (List<Document>) list;
                                    List<DocumentDto>  documentDtos = documents.stream().map((documentMapper::documentToDocumentDto)).toList();
                                    try {
                                        ObjectMapper objectMapper = new ObjectMapper();
                                        String json = objectMapper.writeValueAsString(documentDtos);
                                        cashflowFieldSingularValue.setValue(json);
                                    } catch (JsonProcessingException e) {
                                        e.printStackTrace();
                                        cashflowFieldSingularValue.setValue("[]");
                                    }

                                }
                                else
                                {
                                    cashflowFieldSingularValue.setValue(value == null ? "" : String.valueOf(value) );
                                }
                                fieldValues.getValues().add(cashflowFieldSingularValue);
                                cashflowFieldValues.add(fieldValues);

                            }


                        }


                    }



                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }


        });
        cashflowRepository.saveAll(cashflowsList);

    }

    public String getLabelFromFieldName(String fieldName) {
        if (fieldName == null || fieldName.isEmpty()) {
            return fieldName;
        }

        String withSpaces = fieldName.replaceAll("([a-z])([A-Z])", "$1 $2");
        return withSpaces.substring(0, 1).toUpperCase() + withSpaces.substring(1);
    }
}
