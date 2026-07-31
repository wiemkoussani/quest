package com.africinvest.erp.service.impl.Cashflow;


import com.africinvest.erp.converters.mappers.Cashflow.CashflowFieldsLiteMapper;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.dto.cashflow.CashflowFieldsLiteDto;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.service.Cashflow.CashflowFieldsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class CashflowFieldsServiceImp implements CashflowFieldsService {

    private final CashflowFieldsRepository cashflowFieldsRepository;
    private final CashflowFieldsLiteMapper cashflowFieldsLiteMapper;


    @Override
    public List<CashflowFieldsLiteDto> getAllActiveAndNonPrincipalCashflowFieldsOrderBySortRank()
    {
        return cashflowFieldsRepository.findByActiveTrueAndIsPrincipalFieldFalseOrderBySortRankAsc()
                .stream().map(
                        cashflowFieldsLiteMapper:: cashflowFieldsToCashflowFieldsLiteDto).toList() ;
    }
    @Override
    public List<CashflowFieldsLiteDto> getAllActiveCashflowFieldsOrderBySortRank()
    {
        return cashflowFieldsRepository.findByActiveTrueOrderBySortRankAsc()
                .stream().map(
                        cashflowFieldsLiteMapper:: cashflowFieldsToCashflowFieldsLiteDto).toList() ;
    }
    @Override
    public void saveCashflowFormulaField(CashflowFields cashflowField)
    {
        List<CashflowFields> cashflowFieldsToSave=new ArrayList<>();
        List<String> cashflowFiledsKeys = new ArrayList<>();
        if(cashflowField.getFormula()!=null)
        {
            cashflowFiledsKeys= extractKeysFromFormula(cashflowField.getFormula());
        }

        cashflowFieldsRepository.findByLabelKeyIsInAndActiveTrue(cashflowFiledsKeys).forEach(field->
        {
            if (field.getDependents() != null &&
                field.getDependents().stream().noneMatch
                        (dep -> dep.getLabelKey().equals(cashflowField.getLabelKey())))
            {
                field.getDependents().add(cashflowField);
                cashflowFieldsToSave.add(field);
            }

        });

        cashflowFieldsRepository.saveAll(cashflowFieldsToSave);
    }

    @Override
    public List<String> extractKeysFromFormula(String formula) {
        List<String> variables = new ArrayList<>();


        Pattern pattern = Pattern.compile("[A-Za-z_][A-Za-z0-9_.]*");
        Matcher matcher = pattern.matcher(formula);

        while (matcher.find()) {
            String variable = matcher.group();
            variables.add(variable);
        }

        return variables;
    }
}
