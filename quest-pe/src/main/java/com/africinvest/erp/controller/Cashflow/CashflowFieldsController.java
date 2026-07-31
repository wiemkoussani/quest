package com.africinvest.erp.controller.Cashflow;


import com.africinvest.erp.dto.cashflow.CashflowFieldsLiteDto;
import com.africinvest.erp.service.Cashflow.CashflowFieldsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/cashflow-fields")
public class CashflowFieldsController {

    private final CashflowFieldsService cashflowFieldsService;

    @GetMapping()
    public ResponseEntity<List<CashflowFieldsLiteDto>> getActiveAndNonPrincipalCashflowFields(
           ) {
        return new ResponseEntity<>(cashflowFieldsService.getAllActiveAndNonPrincipalCashflowFieldsOrderBySortRank(),
                HttpStatus.OK);
    }
    @GetMapping("/withPrincipal")
    public ResponseEntity<List<CashflowFieldsLiteDto>> getActiveCashflowFields(
    ) {
        return new ResponseEntity<>(cashflowFieldsService.getAllActiveCashflowFieldsOrderBySortRank(),
                HttpStatus.OK);
    }
}
