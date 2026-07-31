package com.africinvest.erp.dto.grantmanagement;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@NoArgsConstructor
public class InfrastructureExpensesDto {
    private Long id;
    private Double totalAmountOfInfrastructureWorks;
    private Double governmentCoverageOfInfrastructureExpenses;
    private Double percentage;
    private Double grantToBeAwarded;
    private Double maximumAmount;
}
